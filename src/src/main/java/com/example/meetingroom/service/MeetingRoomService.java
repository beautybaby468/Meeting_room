package com.example.meetingroom.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.meetingroom.dto.RoomQueryDTO;
import com.example.meetingroom.entity.MeetingRoom;

/**
 * 会议室业务接口
 */
public interface MeetingRoomService extends IService<MeetingRoom> {

    /** 条件分页查询 */
    IPage<MeetingRoom> queryPage(RoomQueryDTO query);

    /** 查询所有启用的会议室 */
    java.util.List<MeetingRoom> listEnabled();
}
