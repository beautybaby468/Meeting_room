package com.example.meetingroom.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.meetingroom.entity.OperationLog;
import com.example.meetingroom.mapper.OperationLogMapper;
import com.example.meetingroom.service.OperationLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** 操作日志服务实现（拓展功能7） */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog>
        implements OperationLogService {

    @Override
    public void log(Long userId, String username, String type, String description) {
        OperationLog l = new OperationLog();
        l.setUserId(userId);
        l.setUsername(username);
        l.setOperationType(type);
        l.setDescription(description);
        l.setOperationTime(LocalDateTime.now());
        baseMapper.insert(l);
    }

    @Override
    public IPage<OperationLog> pageList(Integer page, Integer size) {
        return baseMapper.selectPage(new Page<>(page, size),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OperationLog>()
                        .orderByDesc(OperationLog::getOperationTime));
    }
}
