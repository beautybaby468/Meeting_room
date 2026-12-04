package com.example.meetingroom.dto;

import lombok.Data;

/**
 * 会议室筛选查询条件（按容纳人数、位置、设备筛选）
 */
@Data
public class RoomQueryDTO {

    /** 关键字：匹配名称/位置/设备 */
    private String keyword;

    /** 最小容纳人数 */
    private Integer minCapacity;

    /** 位置 */
    private String location;

    /** 设备 */
    private String equipment;

    /** 当前页 */
    private Integer page = 1;

    /** 每页大小 */
    private Integer size = 9;
}
