package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import com.hkms.common.UserContext;
import com.hkms.dto.ReviewCreateDto;
import com.hkms.entity.Review;
import com.hkms.entity.ServiceOrder;
import com.hkms.entity.WorkerProfile;
import com.hkms.mapper.ReviewMapper;
import com.hkms.mapper.ServiceOrderMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.mq.RankMessageProducer;
import com.hkms.service.ReviewService;
import com.hkms.vo.ReviewCreateVo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评价业务实现
 * <p>
 * 平均星级的算法很朴素：新平均分 = (旧平均分 × 旧条数 + 本次得分) ÷ 新条数。
 * 这样不用每次都把所有评价查出来重算，数据量大也不慢。
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final ServiceOrderMapper orderMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final RankMessageProducer rankMessageProducer;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewCreateVo create(ReviewCreateDto dto) {
        Long userId = UserContext.userId();

        // 1. 订单必须是自己的，而且已经完成
        ServiceOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null || !userId.equals(order.getResidentId())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ORDER_NOT_FOUND);
        }
        if (!Integer.valueOf(4).equals(order.getOrderStatus())) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_NOT_FINISHED);
        }

        // 2. 一单一评，数据库也有唯一键兜底
        Long exists = reviewMapper.selectCount(Wrappers.<Review>lambdaQuery()
                .eq(Review::getOrderId, order.getId()));
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.ORDER_STATUS_ERROR, BizMessages.ORDER_ALREADY_REVIEWED);
        }

        // 3. 落库，标签列表用逗号拼成一个字符串存
        Review review = new Review();
        review.setOrderId(order.getId());
        review.setResidentId(userId);
        review.setWorkerId(order.getWorkerId());
        review.setScore(dto.getScore());
        review.setContent(dto.getContent());
        review.setTags(dto.getTags() == null ? null : String.join(",", dto.getTags()));
        review.setIsAnonymous(dto.getIsAnonymous() == null ? 0 : dto.getIsAnonymous());
        reviewMapper.insert(review);

        // 4. 刷新钟点工平均星级
        WorkerProfile worker = workerProfileMapper.selectById(order.getWorkerId());
        ReviewCreateVo vo = new ReviewCreateVo();
        vo.setReviewId(review.getId());
        if (worker != null) {
            int oldCount = worker.getRatingCount() == null ? 0 : worker.getRatingCount();
            BigDecimal oldAvg = worker.getRatingAvg() == null ? BigDecimal.valueOf(5) : worker.getRatingAvg();
            int newCount = oldCount + 1;
            BigDecimal newAvg = oldAvg.multiply(BigDecimal.valueOf(oldCount))
                    .add(BigDecimal.valueOf(dto.getScore()))
                    .divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP);

            workerProfileMapper.update(null, Wrappers.<WorkerProfile>lambdaUpdate()
                    .eq(WorkerProfile::getId, worker.getId())
                    .set(WorkerProfile::getRatingAvg, newAvg)
                    .set(WorkerProfile::getRatingCount, newCount));

            vo.setRatingAvg(newAvg);
            vo.setRatingCount(newCount);
            // 评价后平均星级变了 → 发消息给队列，异步刷新排行榜（事务提交后才发，消费者才能查到新评分）
            rankMessageProducer.sendAfterCommit(worker.getId(), "REVIEW");
        }
        return vo;
    }
}
