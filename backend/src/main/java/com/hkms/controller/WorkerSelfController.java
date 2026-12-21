package com.hkms.controller;

import com.hkms.common.PageResult;
import com.hkms.common.TencentMapGeocoder;
import java.util.List;
import com.hkms.common.Result;
import com.hkms.dto.HallQueryDto;
import com.hkms.dto.OrderAcceptDto;
import com.hkms.dto.OrderActionDto;
import com.hkms.dto.WorkerHealthCertDto;
import com.hkms.dto.WorkerProfileSaveDto;
import com.hkms.dto.WorkerRadiusDto;
import com.hkms.dto.WorkerScheduleSaveDto;
import com.hkms.dto.WorkerSkillSaveDto;
import com.hkms.service.DemandService;
import com.hkms.service.OrderService;
import com.hkms.service.WorkerProfileService;
import com.hkms.utils.DistributedLock;
import com.hkms.vo.HallDemandVo;
import com.hkms.vo.OrderFinishVo;
import com.hkms.vo.WorkerProfileVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * W 组：钟点工端接口
 * <p>
 * 路径统一放在 /worker 下面，和公开的 /workers（钟点工列表）区分开：
 * /workers 谁都能看，/worker 只有登录的钟点工本人能用。
 */
@Tag(name = "钟点工端")
@RestController
@RequestMapping("/worker")
@RequiredArgsConstructor
@PreAuthorize("hasRole('WORKER')")
public class WorkerSelfController {

    private final WorkerProfileService workerProfileService;
    private final DemandService demandService;
    private final OrderService orderService;
    private final DistributedLock distributedLock;
    private final TencentMapGeocoder tencentMapGeocoder;

    /** W01 我的资质详情 */
    @Operation(summary = "W01 我的资质详情")
    @GetMapping("/detail")
    public Result<WorkerProfileVo> detail() {
        return Result.ok(workerProfileService.detail());
    }

    /** W02 保存实名资料 */
    @Operation(summary = "W02 保存实名基本资料")
    @PutMapping("/profile")
    public Result<Map<String, Long>> saveProfile(@RequestBody @Valid WorkerProfileSaveDto dto) {
        return Result.ok(Map.of("workerId", workerProfileService.saveProfile(dto)));
    }

    /** W03 提交健康证 */
    @Operation(summary = "W03 提交健康证")
    @PutMapping("/health-cert")
    public Result<Map<String, Object>> saveHealthCert(@RequestBody @Valid WorkerHealthCertDto dto) {
        return Result.ok(workerProfileService.saveHealthCert(dto));
    }

    /** W04 保存技能 */
    @Operation(summary = "W04 保存技能标签")
    @PutMapping("/skills")
    public Result<Void> saveSkills(@RequestBody @Valid WorkerSkillSaveDto dto) {
        workerProfileService.saveSkills(dto);
        return Result.ok();
    }

    /** W05 保存可服务时段 */
    @Operation(summary = "W05 保存可服务时段")
    @PutMapping("/schedules")
    public Result<Void> saveSchedules(@RequestBody @Valid WorkerScheduleSaveDto dto) {
        workerProfileService.saveSchedules(dto);
        return Result.ok();
    }

    /** W06 保存服务半径 */
    @Operation(summary = "W06 保存接单中心与服务半径")
    @PutMapping("/radius")
    public Result<Void> saveRadius(@RequestBody @Valid WorkerRadiusDto dto) {
        workerProfileService.saveRadius(dto);
        return Result.ok();
    }

    /** W06-1 地址关键词联想（像美团一样输入地点出候选，选一下自动回填地址与经纬度） */
    @Operation(summary = "W06-1 接单地址关键词联想")
    @GetMapping("/radius/suggest")
    public Result<List<Map<String, Object>>> suggestAddress(@RequestParam("keyword") String keyword) {
        return Result.ok(tencentMapGeocoder.suggest(keyword));
    }

    /** W06-2 经纬度转中文地址（浏览器定位当前位置后调用） */
    @Operation(summary = "W06-2 经纬度转中文地址")
    @GetMapping("/radius/location")
    public Result<Map<String, Object>> locateAddress(@RequestParam("lng") double lng,
                                                     @RequestParam("lat") double lat) {
        return Result.ok(tencentMapGeocoder.locate(lng, lat));
    }

    /** W06-3 IP 定位（浏览器定位不可用时的兜底） */
    @Operation(summary = "W06-3 IP 定位")
    @GetMapping("/radius/ip-location")
    public Result<Map<String, Object>> locateByIp() {
        return Result.ok(tencentMapGeocoder.locateByIp());
    }

    /** W07 接单大厅 */
    @Operation(summary = "W07 接单大厅")
    @GetMapping("/demands")
    public Result<PageResult<HallDemandVo>> hall(HallQueryDto query) {
        return Result.ok(demandService.pageHall(query));
    }

    /** W08 接单（用 Redis 分布式锁防止两个钟点工同时抢同一单） */
    @Operation(summary = "W08 接单")
    @PostMapping("/orders/accept")
    public Result<Map<String, Object>> accept(@RequestBody @Valid OrderAcceptDto dto) {
        // 锁的名字带上需求 ID：同一个需求互斥，不同需求互不影响
        // 锁加在 Controller 层：Service 的 @Transactional 提交后才返回这里释放锁，避免"还没提交就放锁"
        return Result.ok(distributedLock.executeWithLock(
                "hk:lock:demand:accept:" + dto.getDemandId(),
                2, 15,
                () -> orderService.accept(dto.getDemandId())));
    }

    /** W09 推进订单状态：START 开始服务 / FINISH 提交完成 */
    @Operation(summary = "W09 开始服务 / 提交完成")
    @PutMapping("/orders/{id}/status")
    public Result<OrderFinishVo> changeStatus(@PathVariable("id") Long id,
                                             @RequestBody @Valid OrderActionDto dto) {
        return Result.ok(orderService.changeStatus(id, dto));
    }
}
