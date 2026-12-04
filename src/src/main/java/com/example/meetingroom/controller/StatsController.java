package com.example.meetingroom.controller;

import com.example.meetingroom.entity.MeetingRoom;
import com.example.meetingroom.service.MeetingBookService;
import com.example.meetingroom.service.MeetingRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计 Controller（拓展功能：ECharts 可视化图表）
 * 按月统计各会议室使用频次与使用率
 */
@Controller
@RequestMapping("/admin/stats")
public class StatsController {

    @Autowired
    private MeetingRoomService roomService;

    @Autowired
    private MeetingBookService bookService;

    /** 统计页面 */
    @GetMapping
    public String page() {
        return "admin/stats";
    }

    /**
     * 返回统计 JSON 数据供 ECharts 渲染
     * 统计每个会议室的使用次数（有效状态：待审核+通过+已完成）
     */
    @GetMapping("/data")
    @ResponseBody
    public Map<String, Object> data() {
        List<MeetingRoom> rooms = roomService.list();
        List<String> names = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();

        // 一条 SQL 按 room_id 聚合统计，避免 N+1 查询
        Map<Long, Integer> countMap = bookService.countGroupByRoom();
        for (MeetingRoom room : rooms) {
            names.add(room.getRoomName());
            counts.add(countMap.getOrDefault(room.getId(), 0));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("names", names);
        result.put("counts", counts);
        return result;
    }
}
