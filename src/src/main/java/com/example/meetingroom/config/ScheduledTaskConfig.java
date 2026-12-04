package com.example.meetingroom.config;

import com.example.meetingroom.service.MeetingBookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

/**
 * 定时任务（拓展功能第 9 项）：
 * 每隔一段时间自动将已结束的"审核通过"预定状态改为"已完成"
 * 调度开关 @EnableScheduling 与任务方法放在同一配置类，职责集中
 */
@Component
@EnableScheduling
public class ScheduledTaskConfig {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskConfig.class);

    @Autowired
    private MeetingBookService bookService;

    /** 每 5 分钟执行一次（cron: 秒 分 时 日 月 周） */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void finishExpiredBookings() {
        int count = bookService.finishExpiredBookings();
        if (count > 0) {
            log.info("定时任务：已将 {} 条已结束预定更新为已完成", count);
        }
    }
}
