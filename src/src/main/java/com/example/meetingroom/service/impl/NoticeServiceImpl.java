package com.example.meetingroom.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.meetingroom.entity.Notice;
import com.example.meetingroom.mapper.NoticeMapper;
import com.example.meetingroom.service.NoticeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告业务实现
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    public List<Notice> listShowNotices() {
        return baseMapper.selectShowNotices();
    }
}
