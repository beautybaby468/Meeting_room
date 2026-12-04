-- ============================================
-- 会议室预定系统 数据库初始化脚本
-- 兼容 MySQL 5.5 / 8.0，字符集统一 utf8mb4
-- ============================================

CREATE DATABASE IF NOT EXISTS meeting_room DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE meeting_room;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS user;
CREATE TABLE user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    real_name   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    role        TINYINT      NOT NULL DEFAULT 0 COMMENT '角色：0普通用户 1管理员',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1正常',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    -- 拓展功能5：密保找回 + 头像
    security_question VARCHAR(200) DEFAULT NULL COMMENT '密保问题',
    security_answer   VARCHAR(100) DEFAULT NULL COMMENT '密保答案（MD5）',
    avatar            LONGBLOB     COMMENT '头像（BLOB）',
    avatar_type       VARCHAR(50)  DEFAULT NULL COMMENT '头像类型',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 会议室表
-- ----------------------------
DROP TABLE IF EXISTS meeting_room;
CREATE TABLE meeting_room (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    room_name   VARCHAR(100) NOT NULL COMMENT '会议室名称',
    capacity    INT          NOT NULL COMMENT '容纳人数',
    location    VARCHAR(100) DEFAULT NULL COMMENT '所在位置',
    equipment   VARCHAR(500) DEFAULT NULL COMMENT '可用设备',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0停用 1启用',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室表';

-- ----------------------------
-- 3. 预定表（核心业务表）
-- ----------------------------
DROP TABLE IF EXISTS meeting_book;
CREATE TABLE meeting_book (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id         BIGINT       NOT NULL COMMENT '预定人id',
    room_id         BIGINT       NOT NULL COMMENT '会议室id',
    start_time      DATETIME     NOT NULL COMMENT '开始时间',
    end_time        DATETIME     NOT NULL COMMENT '结束时间',
    purpose         VARCHAR(500) DEFAULT NULL COMMENT '会议用途',
    participant_num INT          DEFAULT NULL COMMENT '参会人数',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0待审核 1通过 2驳回 3取消 4已完成',
    audit_msg       VARCHAR(500) DEFAULT NULL COMMENT '审核意见/驳回理由',
    audit_time      DATETIME     DEFAULT NULL COMMENT '审核时间',
    create_time     DATETIME     DEFAULT NULL COMMENT '创建时间',
    -- 拓展功能4：附件（BLOB）
    attachment      LONGBLOB     COMMENT '会议方案附件',
    attachment_name VARCHAR(200) DEFAULT NULL COMMENT '附件文件名',
    -- 拓展功能1：站内通知
    notified        TINYINT      NOT NULL DEFAULT 0 COMMENT '站内通知：0未通知 1已通知',
    PRIMARY KEY (id),
    -- ★ 任务书明确要求：room_id + start_time 联合索引，加速冲突查询
    KEY idx_room_start (room_id, start_time),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预定表';

-- ----------------------------
-- 4. 公告表
-- ----------------------------
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title         VARCHAR(200) NOT NULL COMMENT '标题',
    content       TEXT         COMMENT '内容',
    publisher_id  BIGINT       DEFAULT NULL COMMENT '发布人id',
    publish_time  DATETIME     DEFAULT NULL COMMENT '发布时间',
    is_show       TINYINT      NOT NULL DEFAULT 1 COMMENT '是否首页展示：0否 1是',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ----------------------------
-- 5. 操作日志表（拓展功能7）
-- ----------------------------
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id        BIGINT       DEFAULT NULL COMMENT '操作人id',
    username       VARCHAR(50)  DEFAULT NULL COMMENT '操作人用户名',
    operation_type VARCHAR(50)  NOT NULL COMMENT '操作类型',
    description    VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
    operation_time DATETIME     DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_opt_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================
-- 初始化测试数据
-- ============================================

-- 说明：初始账号 admin / 123456、zhangsan / 123456 由程序启动时
--       通过 DataInitializer 自动创建（用 BCrypt 实时加密，避免手工哈希出错），
--       因此这里不再手工插入 user 数据。

-- 会议室测试数据
INSERT INTO meeting_room (room_name, capacity, location, equipment, status, remark, create_time) VALUES
('第一会议室', 20, 'A座3楼', '投影仪、麦克风、视频会议终端', 1, '大型会议室', NOW()),
('第二会议室', 10, 'A座4楼', '投影仪、白板', 1, '中型会议室', NOW()),
('第三会议室', 6,  'B座2楼', '视频会议终端', 1, '小型洽谈室', NOW()),
('贵宾接待室', 8,  'B座1楼', '投影仪、音响', 0, '临时停用', NOW());

-- 公告测试数据
INSERT INTO notice (title, content, publisher_id, publish_time, is_show) VALUES
('欢迎使用会议室预定系统', '请各位同事在使用会议室前，提前在系统中提交预定申请，经管理员审核通过后方可使用。', 1, NOW(), 1);

-- ============================================
-- 说明：
-- 1. 初始管理员 admin / 123456、普通用户 zhangsan / 123456
--    由 DataInitializer 在启动时自动创建（BCrypt 加密）
-- 2. 公告的 publisher_id=1 对应 admin 账号
-- ============================================
