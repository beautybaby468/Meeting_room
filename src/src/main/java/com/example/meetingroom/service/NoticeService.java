package com.example.meetingroom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.meetingroom.entity.Notice;

import java.util.List;

/**
 * 公告业务接口
 */
public interface NoticeService extends IService<Notice> {

    /** 首页展示的公告 */
    List<Notice> listShowNotices();
}
