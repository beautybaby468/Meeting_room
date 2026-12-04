package com.example.meetingroom.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 提交预定申请的表单对象
 */
@Data
public class BookingDTO {

    @NotNull(message = "会议室不能为空")
    private Long roomId;

    @NotNull(message = "开始时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endTime;

    @NotBlank(message = "会议用途不能为空")
    private String purpose;

    @NotNull(message = "参会人数不能为空")
    @Min(value = 1, message = "参会人数至少为 1")
    private Integer participantNum;

    // 附件上传（multipart）=====
    /** 会议方案附件 */
    private org.springframework.web.multipart.MultipartFile attachmentFile;
}
