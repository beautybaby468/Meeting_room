package com.example.meetingroom.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.meetingroom.common.BusinessException;
import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.dto.RoomQueryDTO;
import com.example.meetingroom.dto.NoticeFormDTO;
import com.example.meetingroom.entity.MeetingBook;
import com.example.meetingroom.entity.MeetingRoom;
import com.example.meetingroom.entity.Notice;
import com.example.meetingroom.entity.User;
import com.example.meetingroom.interceptor.LoginInterceptor;
import com.example.meetingroom.service.MeetingBookService;
import com.example.meetingroom.service.MeetingRoomService;
import com.example.meetingroom.service.NoticeService;
import com.example.meetingroom.service.OperationLogService;
import com.example.meetingroom.entity.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 管理员 Controller：会议室管理、预定审核、公告管理
 * 路径统一以 /admin 开头，由 LoginInterceptor 做角色拦截
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private MeetingRoomService roomService;

    @Autowired
    private MeetingBookService bookService;

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private OperationLogService logService;

    // ========== 会议室管理 ==========

    @GetMapping("/rooms")
    public String rooms(RoomQueryDTO query, Model model) {
        IPage<MeetingRoom> page = roomService.queryPage(query);
        model.addAttribute("page", page);
        model.addAttribute("query", query);
        return "admin/rooms";
    }

    @GetMapping("/room/edit")
    public String roomEdit(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("room", id == null ? new MeetingRoom() : roomService.getById(id));
        return "admin/room-edit";
    }

    @PostMapping("/room/save")
    public String roomSave(@ModelAttribute MeetingRoom room) {
        // 会议室信息校验
        if (room.getRoomName() == null || room.getRoomName().isBlank()) {
            return "redirect:/admin/rooms?error=" + encode("会议室名称不能为空");
        }
        if (room.getCapacity() == null || room.getCapacity() < 1) {
            return "redirect:/admin/rooms?error=" + encode("容纳人数必须大于 0");
        }
        if (room.getCreateTime() == null) {
            room.setCreateTime(LocalDateTime.now());
        }
        roomService.saveOrUpdate(room);
        return "redirect:/admin/rooms?saved";
    }

    /** URL 编码 */
    private String encode(String text) {
        return java.net.URLEncoder.encode(text, java.nio.charset.StandardCharsets.UTF_8);
    }

    @PostMapping("/room/delete")
    public String roomDelete(@RequestParam Long id) {
        try {
            roomService.removeById(id);
        } catch (BusinessException e) {
            return "redirect:/admin/rooms?error=" + encode(e.getMessage());
        }
        return "redirect:/admin/rooms?deleted";
    }

    @PostMapping("/room/toggle")
    public String roomToggle(@RequestParam Long id) {
        MeetingRoom room = roomService.getById(id);
        if (room != null) {
            // 用 SQL 直接翻转状态，避免 null 拆箱 NPE 与魔法值
            int enabled = StatusCode.RoomStatus.ENABLED.getCode();
            int disabled = StatusCode.RoomStatus.DISABLED.getCode();
            roomService.update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<MeetingRoom>()
                    .eq(MeetingRoom::getId, id)
                    .set(MeetingRoom::getStatus,
                         Integer.valueOf(enabled).equals(room.getStatus()) ? disabled : enabled));
        }
        return "redirect:/admin/rooms";
    }

    // ========== 预定审核 ==========

    @GetMapping("/bookings")
    public String bookings(@RequestParam(defaultValue = "1") Integer page, Model model) {
        IPage<MeetingBook> result = bookService.allBooks(page, 10);
        model.addAttribute("page", result);
        return "admin/bookings";
    }

    @PostMapping("/booking/approve")
    public String approve(@SessionAttribute(LoginInterceptor.SESSION_USER) User admin,
                          @RequestParam Long bookId, @RequestParam(required = false) String auditMsg) {
        bookService.approve(bookId, auditMsg);
        // 拓展功能7：记录审核日志；拓展功能1：审核即产生站内通知(notified=0)
        logService.log(admin.getId(), admin.getUsername(), "BOOK_APPROVE", "审核通过预定，记录ID：" + bookId);
        return "redirect:/admin/bookings?approved";
    }

    @PostMapping("/booking/reject")
    public String reject(@SessionAttribute(LoginInterceptor.SESSION_USER) User admin,
                         @RequestParam Long bookId, @RequestParam String auditMsg) {
        bookService.reject(bookId, auditMsg);
        logService.log(admin.getId(), admin.getUsername(), "BOOK_REJECT", "驳回预定，记录ID：" + bookId + "，理由：" + auditMsg);
        return "redirect:/admin/bookings?rejected";
    }

    // ========== 公告管理 ==========

    @GetMapping("/notices")
    public String notices(Model model) {
        model.addAttribute("notices", noticeService.list());
        return "admin/notices";
    }

    @GetMapping("/notice/edit")
    public String noticeEdit(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("notice", id == null ? new Notice() : noticeService.getById(id));
        return "admin/notice-edit";
    }

    @PostMapping("/notice/save")
    public String noticeSave(@SessionAttribute(LoginInterceptor.SESSION_USER) User user,
                             @ModelAttribute NoticeFormDTO form,
                             @RequestParam(required = false) Long id) {
        // 用专用 DTO 只接收安全字段，id 单独接收
        Notice notice = (id == null) ? new Notice() : noticeService.getById(id);
        if (notice == null) {
            return "redirect:/admin/notices?error=公告不存在";
        }
        notice.setTitle(form.getTitle());
        notice.setContent(form.getContent());
        notice.setIsShow(form.getIsShow());
        if (notice.getPublishTime() == null) {
            notice.setPublishTime(LocalDateTime.now());
        }
        notice.setPublisherId(user.getId());
        noticeService.saveOrUpdate(notice);
        return "redirect:/admin/notices?saved";
    }

    @PostMapping("/notice/delete")
    public String noticeDelete(@RequestParam Long id) {
        noticeService.removeById(id);
        return "redirect:/admin/notices?deleted";
    }

    // 拓展功能7：操作日志 

    @GetMapping("/logs")
    public String logs(@RequestParam(defaultValue = "1") Integer page, Model model) {
        IPage<OperationLog> result = logService.pageList(page, 15);
        model.addAttribute("page", result);
        return "admin/logs";
    }
}
