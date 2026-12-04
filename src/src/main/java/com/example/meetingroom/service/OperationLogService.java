package com.example.meetingroom.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.meetingroom.entity.OperationLog;

/** 操作日志服务（拓展功能7） */
public interface OperationLogService extends IService<OperationLog> {

    /** 记录一条操作日志 */
    void log(Long userId, String username, String type, String description);

    /** 分页查询日志 */
    IPage<OperationLog> pageList(Integer page, Integer size);
}
