package com.example.meetingroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.meetingroom.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

/** 操作日志 Mapper（拓展功能7） */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
