package com.example.meetingroom.common;

import lombok.Getter;

/**
 * 状态码与业务枚举统一管理（任务书要求：状态码用常量/配置管理，不写死在代码里）
 */
public class StatusCode {

    /** 统一响应状态码 */
    public static final int SUCCESS = 200;
    public static final int ERROR = 500;
    public static final int PARAM_ERROR = 400;
    public static final int NOT_LOGIN = 401;
    public static final int NO_PERMISSION = 403;

    /** 用户角色 */
    @Getter
    public enum Role {
        USER(0, "普通用户"),
        ADMIN(1, "管理员");

        private final int code;
        private final String desc;

        Role(int code, String desc) {
            this.code = code;
            this.desc = desc;
        }
    }

    /** 预定状态 */
    @Getter
    public enum BookingStatus {
        PENDING(0, "待审核"),
        APPROVED(1, "审核通过"),
        REJECTED(2, "审核驳回"),
        CANCELLED(3, "已取消"),
        COMPLETED(4, "已完成");

        private final int code;
        private final String desc;

        BookingStatus(int code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        /** 根据 code 获取描述 */
        public static String getDescByCode(int code) {
            for (BookingStatus s : BookingStatus.values()) {
                if (s.code == code) {
                    return s.desc;
                }
            }
            return "未知状态";
        }

        /** 判断某状态是否占用会议室时段（有效占用 = 待审核 + 审核通过） */
        public static boolean isOccupying(int code) {
            return code == PENDING.code || code == APPROVED.code;
        }
    }

    /** 会议室状态 */
    @Getter
    public enum RoomStatus {
        DISABLED(0, "停用"),
        ENABLED(1, "启用");

        private final int code;
        private final String desc;

        RoomStatus(int code, String desc) {
            this.code = code;
            this.desc = desc;
        }
    }
}
