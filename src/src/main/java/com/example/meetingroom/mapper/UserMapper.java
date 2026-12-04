package com.example.meetingroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.meetingroom.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper：继承 BaseMapper 即拥有基础 CRUD，无需写 SQL
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
