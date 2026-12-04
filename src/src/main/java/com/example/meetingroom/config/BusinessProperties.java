package com.example.meetingroom.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 业务参数配置绑定（对应 application.yml 中的 business 节点）
 * 任务书要求：容量上限、可选时段等不写死在代码里
 */
@Data
@Component
@ConfigurationProperties(prefix = "business")
public class BusinessProperties {

    /** 会议室容量上限 */
    private Integer maxCapacity = 500;

    /** 预定时长步长（分钟） */
    private Integer timeStep = 30;

    /** 可选时段 */
    private TimeRange timeRange = new TimeRange();

    @Data
    public static class TimeRange {
        private String start = "08:00";
        private String end = "20:00";
    }
}
