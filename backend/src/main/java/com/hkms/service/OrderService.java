package com.hkms.service;

import com.hkms.common.PageResult;
import com.hkms.dto.OrderActionDto;
import com.hkms.dto.OrderCancelDto;
import com.hkms.dto.OrderCreateDto;
import com.hkms.dto.OrderQueryDto;
import com.hkms.vo.OrderCancelVo;
import com.hkms.vo.OrderCreateVo;
import com.hkms.vo.OrderFinishVo;
import com.hkms.vo.OrderVo;
import java.util.Map;

/**
 * 订单业务：居民下单/取消/确认完成，钟点工接单/推进状态
 */
public interface OrderService {

    /** 居民在候选页选中某个钟点工后下单 */
    OrderCreateVo create(OrderCreateDto dto);

    /** 当前登录人（居民或钟点工）的订单分页 */
    PageResult<OrderVo> pageMine(OrderQueryDto query);

    /** 居民取消订单 */
    OrderCancelVo cancel(Long orderId, OrderCancelDto dto);

    /** 居民确认服务完成 */
    OrderFinishVo finish(Long orderId);

    /** 钟点工在大厅接单 */
    Map<String, Object> accept(Long demandId);

    /** 钟点工推进订单：START 开始服务 / FINISH 提交完成 */
    OrderFinishVo changeStatus(Long orderId, OrderActionDto dto);
}
