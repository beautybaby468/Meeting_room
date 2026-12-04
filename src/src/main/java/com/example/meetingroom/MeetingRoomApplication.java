package com.example.meetingroom;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 会议室预定系统启动类
 *
 * @SpringBootApplication 是 Spring Boot 的核心注解，它组合了：
 *   1. @SpringBootConfiguration —— 标记为配置类
 *   2. @EnableAutoConfiguration —— 开启自动配置（Spring Boot 的魔法）
 *   3. @ComponentScan —— 扫描当前包及子包下的组件（@Controller/@Service 等）
 *
 * @MapperScan 扫描 MyBatis 的 Mapper 接口，无需在每个接口上写 @Mapper
 */
@SpringBootApplication
@MapperScan("com.example.meetingroom.mapper")
public class MeetingRoomApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeetingRoomApplication.class, args);
        System.out.println("===== 会议室预定系统启动成功 =====");
        System.out.println("访问地址: http://localhost:8080/");
    }
}
