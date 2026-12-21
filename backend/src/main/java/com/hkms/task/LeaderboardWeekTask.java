package com.hkms.task;

import com.hkms.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 周榜定时任务：每周一 00:00 结算上周榜并存档，然后清零开始新一周统计。
 * （启动类上已有 @EnableScheduling，所以 @Scheduled 会生效）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LeaderboardWeekTask {

    private final LeaderboardService leaderboardService;

    /** cron 含义：秒 分 时 日 月 周 —— 每周一 0 点 0 分 0 秒执行 */
    @Scheduled(cron = "0 0 0 * * MON")
    public void settleWeekly() {
        log.info("周榜定时任务开始执行");
        leaderboardService.settleAndReset();
    }
}