CREATE DATABASE IF NOT EXISTS canteen_delivery DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE canteen_delivery;

-- 送货明细表
CREATE TABLE IF NOT EXISTS `t_delivery_detail` (
    `id`                        BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    `delivery_date`             DATE            NOT NULL               COMMENT '送货日期',
    `canteen_name`              VARCHAR(100)    NOT NULL               COMMENT '食堂名称',
    `channel`                   VARCHAR(100)    DEFAULT NULL           COMMENT '渠道',
    `product_category`          VARCHAR(100)    DEFAULT NULL           COMMENT '商品分类',
    `product_name`              VARCHAR(200)    NOT NULL               COMMENT '商品名称',
    `product_spec`              VARCHAR(100)    NOT NULL               COMMENT '商品规格',
    `product_unit`              VARCHAR(50)     DEFAULT NULL           COMMENT '商品单位',
    `delivery_quantity`         DECIMAL(12, 2)  NOT NULL DEFAULT 0.00  COMMENT '送货数量',
    `base_price`                DECIMAL(10, 2)  DEFAULT NULL           COMMENT '基准价',
    `discounted_price`          DECIMAL(10, 2)  DEFAULT NULL           COMMENT '折扣后单价',
    `pre_settlement_amount`     DECIMAL(12, 2)  DEFAULT NULL           COMMENT '预结算金额',
    `discounted_pre_settlement` DECIMAL(12, 2)  DEFAULT NULL           COMMENT '折扣后预结算金额',
    `use_date`                  DATE            DEFAULT NULL           COMMENT '使用日期',
    `return_info`               VARCHAR(255)    DEFAULT NULL           COMMENT '退货情况',
    `remark`                    TEXT            DEFAULT NULL           COMMENT '备注',
    `create_time`               DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`               DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_detail` (`delivery_date`, `canteen_name`, `product_name`, `product_spec`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '送货明细表';

-- 导入日志表
CREATE TABLE IF NOT EXISTS `t_import_log` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `file_name`    VARCHAR(255) NOT NULL               COMMENT '原始文件名',
    `file_md5`     CHAR(32)     NOT NULL               COMMENT '文件 MD5 值',
    `total_rows`   INT          NOT NULL DEFAULT 0     COMMENT '解析总行数',
    `inserted`     INT          NOT NULL DEFAULT 0     COMMENT '新增条数',
    `updated`      INT          NOT NULL DEFAULT 0     COMMENT '更新条数',
    `status`       VARCHAR(20)  NOT NULL               COMMENT 'SUCCESS/PARTIAL/FAILED',
    `error_detail` TEXT         DEFAULT NULL           COMMENT '错误详情 JSON',
    `import_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '导入时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_file_md5` (`file_md5`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '导入日志表';