package com.example.meetingroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.meetingroom.dto.RoomQueryDTO;
import com.example.meetingroom.entity.MeetingRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;


/**
 * 会议室 Mapper
 */
@Mapper
public interface MeetingRoomMapper extends BaseMapper<MeetingRoom> {

    /**
     * 按条件分页查询会议室（名称/位置/设备模糊匹配，容纳人数筛选）
     * 排序字段固定为 create_time，不使用 ${} 拼接，无 SQL 注入风险
     */
    @Select("<script>" +
            "SELECT * FROM meeting_room WHERE 1=1 " +
            "<if test='query.keyword != null and query.keyword != \"\"'>" +
            " AND (room_name LIKE CONCAT('%',#{query.keyword},'%') " +
            " OR location LIKE CONCAT('%',#{query.keyword},'%') " +
            " OR equipment LIKE CONCAT('%',#{query.keyword},'%'))" +
            "</if>" +
            "<if test='query.location != null and query.location != \"\"'>" +
            " AND location LIKE CONCAT('%',#{query.location},'%')" +
            "</if>" +
            "<if test='query.equipment != null and query.equipment != \"\"'>" +
            " AND equipment LIKE CONCAT('%',#{query.equipment},'%')" +
            "</if>" +
            "<if test='query.minCapacity != null'>" +
            " AND capacity &gt;= #{query.minCapacity}" +
            "</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    IPage<MeetingRoom> selectByQuery(Page<?> page, @Param("query") RoomQueryDTO query);
}
