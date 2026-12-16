package com.hkms.service;

import com.hkms.dto.WorkerHealthCertDto;
import com.hkms.dto.WorkerProfileSaveDto;
import com.hkms.dto.WorkerRadiusDto;
import com.hkms.dto.WorkerScheduleSaveDto;
import com.hkms.dto.WorkerSkillSaveDto;
import com.hkms.vo.WorkerProfileVo;
import java.util.Map;

/**
 * 钟点工"我的档案"业务（W 组）
 * <p>
 * 所有方法都只操作当前登录钟点工自己的档案，
 * 档案里没有 userId 参数，是因为 userId 一律从登录信息里取，防止越权改别人。
 */
public interface WorkerProfileService {

    /** W01 查询我的资质详情（含技能、时段） */
    WorkerProfileVo detail();

    /** W02 保存实名基本信息，保存后重新进入待审核 */
    Long saveProfile(WorkerProfileSaveDto dto);

    /** W03 提交健康证，返回距到期天数 */
    Map<String, Object> saveHealthCert(WorkerHealthCertDto dto);

    /** W04 保存技能（整体覆盖） */
    void saveSkills(WorkerSkillSaveDto dto);

    /** W05 保存可服务时段（整体覆盖） */
    void saveSchedules(WorkerScheduleSaveDto dto);

    /** W06 保存接单中心与服务半径 */
    void saveRadius(WorkerRadiusDto dto);
}
