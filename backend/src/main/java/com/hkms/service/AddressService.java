package com.hkms.service;

import com.hkms.dto.AddressSaveDto;
import com.hkms.vo.AddressVo;

import java.util.List;

/**
 * 居民服务地址：只服务"当前登录的居民本人"，userId 一律从 UserContext 取
 */
public interface AddressService {

    /** 查询我的地址列表（默认地址排第一） */
    List<AddressVo> listMine();

    /** 新增一条地址，返回回填后的地址 ID */
    Long add(AddressSaveDto dto);

    /** 修改地址：只能改自己的，返回修改后的地址 ID */
    Long update(Long addressId, AddressSaveDto dto);

    /** 删除地址（逻辑删除，deleted 置 1） */
    void remove(Long addressId);
}
