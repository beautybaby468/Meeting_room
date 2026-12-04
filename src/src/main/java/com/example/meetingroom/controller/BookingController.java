package com.example.meetingroom.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.meetingroom.common.BusinessException;
import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.config.BusinessProperties;
import com.example.meetingroom.dto.BookingDTO;
import com.example.meetingroom.entity.MeetingBook;
import com.example.meetingroom.entity.MeetingRoom;
import com.example.meetingroom.entity.User;
import com.example.meetingroom.interceptor.LoginInterceptor;
import com.example.meetingroom.service.MeetingBookService;
import com.example.meetingroom.service.MeetingRoomService;
import com.example.meetingroom.service.OperationLogService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 预定 Controller（用户端：提交、查看本人预定、取消）
 */
@Controller
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private MeetingBookService bookService;

    @Autowired
    private MeetingRoomService roomService;

    @Autowired
    private OperationLogService logService;

    @Autowired
    private BusinessProperties businessProperties;

    /** 填充时间选择器的配置（时段/步长），供表单页及错误回显使用 */
    private void fillTimeConfig(Model model) {
        BusinessProperties.TimeRange range = businessProperties.getTimeRange();
        model.addAttribute("timeStart", range == null ? "08:00" : range.getStart());
        model.addAttribute("timeEnd", range == null ? "20:00" : range.getEnd());
        model.addAttribute("timeStep", businessProperties.getTimeStep() == null ? 30 : businessProperties.getTimeStep());
    }

    /** 提交预定申请 */
    @PostMapping("/submit")
    public String submit(@SessionAttribute(LoginInterceptor.SESSION_USER) User user,
                         @Valid @ModelAttribute BookingDTO dto,
                         BindingResult bindingResult,
                         Model model) {
        // 参数校验失败（非空/格式），回到表单页并提示
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", bindingResult.getFieldError().getDefaultMessage());
            model.addAttribute("room", roomService.getById(dto.getRoomId()));
            fillTimeConfig(model);
            return "booking-form";
        }
        try {
            bookService.submitBooking(user.getId(), dto);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("room", roomService.getById(dto.getRoomId()));
            fillTimeConfig(model);
            return "booking-form";
        }
        // 拓展功能7：记录提交日志
        logService.log(user.getId(), user.getUsername(), "BOOK_SUBMIT", "提交预定申请：" + dto.getPurpose());
        return "redirect:/booking/my?success";
    }

    /** 我的预定（分页） */
    @GetMapping("/my")
    public String myBooks(@SessionAttribute(LoginInterceptor.SESSION_USER) User user,
                          @RequestParam(defaultValue = "1") Integer page,
                          Model model) {
        IPage<MeetingBook> result = bookService.myBooks(user.getId(), page, 10);
        model.addAttribute("page", result);
        return "my-bookings";
    }

    /** 取消预定 */
    @PostMapping("/cancel")
    public String cancel(@SessionAttribute(LoginInterceptor.SESSION_USER) User user,
                         @RequestParam Long bookId) {
        bookService.cancel(bookId, user.getId()); // 传入登录用户 id，后端强制校验越权
        logService.log(user.getId(), user.getUsername(), "BOOK_CANCEL", "取消预定，记录ID：" + bookId);
        return "redirect:/booking/my?cancelled";
    }

    /** 日历视图：查询某会议室某天的占用情况 */
    @GetMapping("/schedule")
    public String schedule(@RequestParam(required = false) Long roomId,
                           @RequestParam(required = false) LocalDate date,
                           Model model) {
        if (roomId == null) {
            roomId = roomService.listEnabled().stream()
                    .findFirst().map(MeetingRoom::getId).orElse(0L);
        }
        if (date == null) {
            date = LocalDate.now();
        }
        List<MeetingBook> schedule = bookService.daySchedule(roomId, date);
        model.addAttribute("rooms", roomService.listEnabled());
        model.addAttribute("selectedRoomId", roomId);
        model.addAttribute("date", date);
        model.addAttribute("schedule", schedule);
        return "schedule";
    }

    // ===== 拓展功能1：站内通知（审核结果）=====

    /** 消息中心：查看审核结果通知 */
    @GetMapping("/notices")
    public String notices(@SessionAttribute(LoginInterceptor.SESSION_USER) User user,
                          Model model) {
        model.addAttribute("notices", bookService.unreadNotices(user.getId()));
        return "notices";
    }

    /** 标记通知为已读 */
    @PostMapping("/notice/read")
    public String markRead(@RequestParam Long bookId) {
        bookService.markNotified(bookId);
        return "redirect:/booking/notices";
    }

    // ===== 拓展功能4：附件下载 =====

    /** 下载会议方案附件 */
    @GetMapping("/attachment/{id}")
    @ResponseBody
    public ResponseEntity<byte[]> downloadAttachment(@PathVariable Long id,
                                                     @SessionAttribute(LoginInterceptor.SESSION_USER) User user) {
        MeetingBook book = bookService.getById(id);
        if (book == null || book.getAttachment() == null) {
            return ResponseEntity.notFound().build();
        }
        // 越权防护：仅本人或管理员可下载附件
        boolean isAdmin = user.getRole() != null
                && user.getRole() == StatusCode.Role.ADMIN.getCode();
        if (!isAdmin && !book.getUserId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }
        String fileName = book.getAttachmentName() == null ? "attachment.bin" : book.getAttachmentName();
        String encoded = java.net.URLEncoder.encode(fileName, java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encoded + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(book.getAttachment());
    }
}
