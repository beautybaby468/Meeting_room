package com.example.meetingroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.meetingroom.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 公告 Mapper
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {

    /** 查询首页展示的公告 */
    @Select("SELECT n.*, u.username AS publisherName FROM notice n " +
            "LEFT JOIN user u ON n.publisher_id = u.id " +
            "WHERE n.is_show = 1 ORDER BY n.publish_time DESC LIMIT 10")
    List<Notice> selectShowNotices();
}
