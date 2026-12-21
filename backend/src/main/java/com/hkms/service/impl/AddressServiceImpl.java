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

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 居民服务地址：userId 只从 UserContext 取
 */
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final ResidentAddressMapper addressMapper;

    /** 广州 11 个区的中心坐标：居民只填"区域"，后端按关键字自动取坐标，不用手填经纬度 */
    private static final Map<String, double[]> DISTRICT_COORDS = new LinkedHashMap<>();
    /** 没匹配到区名时默认用广州市中心（越秀区北京路附近） */
    private static final double[] DEFAULT_COORD = {113.2644, 23.1291};

    static {
        DISTRICT_COORDS.put("越秀", new double[]{113.2668, 23.1291});
        DISTRICT_COORDS.put("海珠", new double[]{113.3170, 23.0838});
        DISTRICT_COORDS.put("荔湾", new double[]{113.2442, 23.1259});
        DISTRICT_COORDS.put("天河", new double[]{113.3612, 23.1247});
        DISTRICT_COORDS.put("白云", new double[]{113.2731, 23.1575});
        DISTRICT_COORDS.put("黄埔", new double[]{113.4597, 23.1065});
        DISTRICT_COORDS.put("番禺", new double[]{113.3844, 22.9376});
        DISTRICT_COORDS.put("花都", new double[]{113.2202, 23.4042});
        DISTRICT_COORDS.put("南沙", new double[]{113.5252, 22.8015});
        DISTRICT_COORDS.put("从化", new double[]{113.5867, 23.5487});
        DISTRICT_COORDS.put("增城", new double[]{113.8296, 23.2607});
    }

    /** 前端没传经纬度时，按区域名自动定位（保证距离匹配/服务半径还能算） */
    private void fillLocation(AddressSaveDto dto) {
        if (dto.getLng() != null && dto.getLat() != null) {
            return;   // 前端/接口显式传了坐标，就以传入的为准
        }
        double[] coord = DEFAULT_COORD;
        String region = dto.getRegion() == null ? "" : dto.getRegion();
        for (Map.Entry<String, double[]> e : DISTRICT_COORDS.entrySet()) {
            if (region.contains(e.getKey())) {
                coord = e.getValue();
                break;
            }
        }
        dto.setLng(BigDecimal.valueOf(coord[0]));
        dto.setLat(BigDecimal.valueOf(coord[1]));
    }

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
        fillLocation(dto);   // 没填经纬度就按区域自动定位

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
        fillLocation(dto);   // 编辑时改了区域且没传坐标，也按新区域自动定位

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
