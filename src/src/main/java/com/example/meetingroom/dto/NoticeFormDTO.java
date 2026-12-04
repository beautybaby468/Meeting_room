package com.example.meetingroom.dto;

import lombok.Data;

/**
 * 公告表单专用 DTO（第9条：避免 @ModelAttribute Notice 全字段绑定导致越权）
 * 只接收前端应提交的安全字段；id 单独用 @RequestParam 接收并校验。
 */
@Data
public class NoticeFormDTO {
    private String title;
    private String content;
    private Integer isShow;
}
