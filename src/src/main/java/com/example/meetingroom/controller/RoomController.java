package com.example.meetingroom.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.meetingroom.dto.RoomQueryDTO;
import com.example.meetingroom.entity.MeetingRoom;
import com.example.meetingroom.service.MeetingRoomService;
import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.config.BusinessProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * 会议室浏览 Controller（用户端：查看与筛选）
 */
@Controller
@RequestMapping("/rooms")
public class RoomController {

    @Autowired
    private MeetingRoomService roomService;

    @Autowired
    private BusinessProperties businessProperties;

    /** 会议室列表（支持筛选 + 分页） */
    @GetMapping
    public String list(RoomQueryDTO query, Model model) {
        IPage<MeetingRoom> page = roomService.queryPage(query);
        model.addAttribute("page", page);
        model.addAttribute("query", query);
        return "rooms";
    }

    /** 会议室详情（跳转提交预定页时带出会议室信息） */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        MeetingRoom room = roomService.getById(id);
        // 会议室不存在或已停用，不允许进入预定页（用枚举，避免魔法值）
        if (room == null || !Integer.valueOf(StatusCode.RoomStatus.ENABLED.getCode()).equals(room.getStatus())) {
            return "redirect:/rooms?error=该会议室不存在或已停用";
        }
        model.addAttribute("room", room);
        // 把可选时段与步长传给前端，限制时间选择器（第2条）
        BusinessProperties.TimeRange range = businessProperties.getTimeRange();
        model.addAttribute("timeStart", range == null ? "08:00" : range.getStart());
        model.addAttribute("timeEnd", range == null ? "20:00" : range.getEnd());
        model.addAttribute("timeStep", businessProperties.getTimeStep() == null ? 30 : businessProperties.getTimeStep());
        return "booking-form";
    }
}
