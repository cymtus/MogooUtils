"-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(50)  NOT NULL               COMMENT '用户名',
    `password`    VARCHAR(200) NOT NULL               COMMENT 'BCrypt 加密密码',
    `real_name`   VARCHAR(50)  DEFAULT NULL           COMMENT '真实姓名',
    `enabled`     TINYINT      NOT NULL DEFAULT 1     COMMENT '启用状态 (1-启用, 0-禁用)',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统用户表';

-- 插入默认管理员用户 (密码: admin123, BCrypt 加密)
-- 实际密文由 BCryptPasswordEncoder 生成后填入
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `enabled`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '系统管理员', 1);
"