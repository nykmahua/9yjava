package com.vire.code.scenario.common.schedules;

import com.vire.code.scenario.config.ScenarioConfig;
import com.vire.code.scenario.common.service.IRecycleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.TimeZone;

/**
 * @author liaojc
 * @date 2024/8/29 15:39
 */
@Component
public class ScenarioSchedule {

    @Autowired
    private ScenarioConfig config;

    @Autowired
    private IRecycleService recycleService;

    /**
     * 清理回收站
     * 每天早上2:00执行定时任务
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanRecycle() {
        // 保留天数
        Integer retainCount = config.getRecent().getRetainCount();
        LocalDateTime oldTime = LocalDateTime.now().minusDays(retainCount);
        ZoneId zoneId = TimeZone.getDefault().toZoneId();
        ZonedDateTime zonedDateTime = oldTime.atZone(zoneId);
        Date oldDate = Date.from(zonedDateTime.toInstant());
        recycleService.deleteExpiredPermanently(oldDate);
    }

    public static void main(String[] args) {
        LocalDateTime oldTime = LocalDateTime.now().minusDays(10);
        ZoneId zoneId = TimeZone.getDefault().toZoneId();
        ZonedDateTime zonedDateTime = oldTime.atZone(zoneId);
        Date oldDate = Date.from(zonedDateTime.toInstant());
        System.out.println(oldDate);
    }
}
