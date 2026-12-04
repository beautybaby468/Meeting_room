-- ============================================
-- 拓展功能数据库升级脚本（在已有数据库上执行，保留数据）
-- ============================================
USE meeting_room;

-- 用户表：密保 + 头像
ALTER TABLE user ADD COLUMN security_question VARCHAR(200) DEFAULT NULL COMMENT '密保问题' AFTER create_time;
ALTER TABLE user ADD COLUMN security_answer VARCHAR(100) DEFAULT NULL COMMENT '密保答案(MD5)' AFTER security_question;
ALTER TABLE user ADD COLUMN avatar LONGBLOB COMMENT '头像' AFTER security_answer;
ALTER TABLE user ADD COLUMN avatar_type VARCHAR(50) DEFAULT NULL COMMENT '头像类型' AFTER avatar;

-- 预定表：附件 + 站内通知
ALTER TABLE meeting_book ADD COLUMN attachment LONGBLOB COMMENT '会议方案附件' AFTER create_time;
ALTER TABLE meeting_book ADD COLUMN attachment_name VARCHAR(200) DEFAULT NULL COMMENT '附件文件名' AFTER attachment;
ALTER TABLE meeting_book ADD COLUMN notified TINYINT NOT NULL DEFAULT 0 COMMENT '站内通知0未1已' AFTER attachment_name;

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id        BIGINT       DEFAULT NULL COMMENT '操作人id',
    username       VARCHAR(50)  DEFAULT NULL COMMENT '操作人用户名',
    operation_type VARCHAR(50)  NOT NULL COMMENT '操作类型',
    description    VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
    operation_time DATETIME     DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_opt_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
