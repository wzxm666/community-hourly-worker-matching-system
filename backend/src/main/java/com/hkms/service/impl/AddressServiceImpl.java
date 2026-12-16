package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import com.hkms.common.UserContext;
import com.hkms.dto.AddressSaveDto;
import com.hkms.entity.ResidentAddress;
import com.hkms.mapper.ResidentAddressMapper;
import com.hkms.service.AddressService;
import com.hkms.vo.AddressVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 居民服务地址：userId 只从 UserContext 取
 */
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final ResidentAddressMapper addressMapper;

    /** R03 我的地址：默认地址排第一，其余新的在前 */
    @Override
    public List<AddressVo> listMine() {
        Long userId = UserContext.userId();

        List<ResidentAddress> list = addressMapper.selectList(
                new LambdaQueryWrapper<ResidentAddress>()
                        .eq(ResidentAddress::getUserId, userId)
                        .orderByDesc(ResidentAddress::getIsDefault)
                        .orderByDesc(ResidentAddress::getId));

        return list.stream().map(a -> {
            AddressVo vo = new AddressVo();      // 传给前端，不带 userId / deleted
            BeanUtils.copyProperties(a, vo);     // 字段同名，一次拷完
            return vo;
        }).toList();
    }

    /** R04 新增地址：设默认时先清掉旧的默认，两步同一事务 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(AddressSaveDto dto) {
        Long userId = UserContext.userId();
        Integer isDefault = Integer.valueOf(1).equals(dto.getIsDefault()) ? 1 : 0;

        if (isDefault == 1) {
            addressMapper.update(null, new LambdaUpdateWrapper<ResidentAddress>()
                    .eq(ResidentAddress::getUserId, userId)
                    .set(ResidentAddress::getIsDefault, 0));
        }

        ResidentAddress entity = new ResidentAddress();
        BeanUtils.copyProperties(dto, entity);   // 6 个业务字段同名，直接拷
        entity.setUserId(userId);               // 这两个 DTO 里没有，单独补
        entity.setIsDefault(isDefault);
        addressMapper.insert(entity);           // 自增 id 会自动回填

        return entity.getId();
    }

    /** R05 修改地址：先按 id + userId 查，查不到就当成"不是你的地址" */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long update(Long addressId, AddressSaveDto dto) {
        Long userId = UserContext.userId();

        ResidentAddress old = addressMapper.selectOne(new LambdaQueryWrapper<ResidentAddress>()
                .eq(ResidentAddress::getId, addressId)
                .eq(ResidentAddress::getUserId, userId));
        if (old == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ADDRESS_NOT_FOUND);
        }

        Integer isDefault = Integer.valueOf(1).equals(dto.getIsDefault()) ? 1 : 0;
        if (isDefault == 1) {
            // 设成默认之前，先把其他的默认取消掉，保证同时只有一条默认地址
            addressMapper.update(null, new LambdaUpdateWrapper<ResidentAddress>()
                    .eq(ResidentAddress::getUserId, userId)
                    .set(ResidentAddress::getIsDefault, 0));
        }

        ResidentAddress entity = new ResidentAddress();
        BeanUtils.copyProperties(dto, entity);
        entity.setId(addressId);
        entity.setIsDefault(isDefault);
        addressMapper.updateById(entity);

        return addressId;
    }

    /** R06 删除地址：逻辑删除，只给本人的数据打标记 */
    @Override
    public void remove(Long addressId) {
        Long userId = UserContext.userId();

        ResidentAddress old = addressMapper.selectOne(new LambdaQueryWrapper<ResidentAddress>()
                .eq(ResidentAddress::getId, addressId)
                .eq(ResidentAddress::getUserId, userId));
        if (old == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.ADDRESS_NOT_FOUND);
        }
        addressMapper.deleteById(addressId);   // 有 logic-delete 配置，这里实际是 update deleted = 1
    }
}
