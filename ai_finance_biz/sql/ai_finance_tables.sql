-- =========================================
-- AI财务报表系统数据库初始化脚本
-- =========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS ai_finance DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ai_finance;

-- =========================================
-- 1. 财务报表主表
-- =========================================
CREATE TABLE IF NOT EXISTS `t_finance_report` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `report_type` VARCHAR(20) NOT NULL COMMENT '报表类型：monthly-月报, quarterly-季报, yearly-年报',
    `report_date` DATE NOT NULL COMMENT '报表日期',
    `report_period` VARCHAR(20) NOT NULL COMMENT '报表期间：2024-01',
    `company_code` VARCHAR(50) DEFAULT NULL COMMENT '公司编码',
    `company_name` VARCHAR(100) DEFAULT NULL COMMENT '公司名称',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿，1-已提交，2-已审核',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_user` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `update_user` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_report_period` (`report_type`, `report_period`, `company_code`),
    KEY `idx_report_date` (`report_date`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务报表主表';

-- =========================================
-- 2. 资产负债表
-- =========================================
CREATE TABLE IF NOT EXISTS `t_balance_sheet` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `report_id` BIGINT NOT NULL COMMENT '报表ID',
    `item_code` VARCHAR(50) NOT NULL COMMENT '科目编码',
    `item_name` VARCHAR(100) NOT NULL COMMENT '科目名称',
    `item_value` DECIMAL(18,2) DEFAULT 0.00 COMMENT '科目金额',
    `item_order` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_report_id` (`report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产负债表';

-- =========================================
-- 3. 利润表
-- =========================================
CREATE TABLE IF NOT EXISTS `t_income_statement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `report_id` BIGINT NOT NULL COMMENT '报表ID',
    `item_code` VARCHAR(50) NOT NULL COMMENT '科目编码',
    `item_name` VARCHAR(100) NOT NULL COMMENT '科目名称',
    `item_value` DECIMAL(18,2) DEFAULT 0.00 COMMENT '科目金额',
    `item_order` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_report_id` (`report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='利润表';

-- =========================================
-- 4. 现金流量表
-- =========================================
CREATE TABLE IF NOT EXISTS `t_cash_flow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `report_id` BIGINT NOT NULL COMMENT '报表ID',
    `item_code` VARCHAR(50) NOT NULL COMMENT '科目编码',
    `item_name` VARCHAR(100) NOT NULL COMMENT '科目名称',
    `item_value` DECIMAL(18,2) DEFAULT 0.00 COMMENT '科目金额',
    `item_order` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_report_id` (`report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='现金流量表';

-- =========================================
-- 5. AI对话记录表
-- =========================================
CREATE TABLE IF NOT EXISTS `t_ai_chat_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `session_id` VARCHAR(100) NOT NULL COMMENT '会话ID',
    `user_id` VARCHAR(50) DEFAULT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL COMMENT '角色：user-用户, assistant-助手',
    `message` TEXT NOT NULL COMMENT '消息内容',
    `message_type` VARCHAR(20) DEFAULT 'text' COMMENT '消息类型：text-文本, image-图片, file-文件',
    `report_type` VARCHAR(20) DEFAULT NULL COMMENT '关联报表类型',
    `report_date` DATE DEFAULT NULL COMMENT '关联报表日期',
    `token_count` INT DEFAULT 0 COMMENT 'Token数量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话记录表';

-- =========================================
-- 6. 财务指标表
-- =========================================
CREATE TABLE IF NOT EXISTS `t_financial_indicator` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `report_id` BIGINT NOT NULL COMMENT '报表ID',
    `indicator_code` VARCHAR(50) NOT NULL COMMENT '指标编码',
    `indicator_name` VARCHAR(100) NOT NULL COMMENT '指标名称',
    `indicator_value` DECIMAL(18,4) DEFAULT 0.00 COMMENT '指标值',
    `unit` VARCHAR(20) DEFAULT '%' COMMENT '单位',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_report_id` (`report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务指标表';

-- =========================================
-- 7. 系统配置表
-- =========================================
CREATE TABLE IF NOT EXISTS `t_system_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` VARCHAR(500) DEFAULT NULL COMMENT '配置值',
    `config_type` VARCHAR(20) DEFAULT 'string' COMMENT '配置类型：string, number, boolean, json',
    `config_desc` VARCHAR(200) DEFAULT NULL COMMENT '配置描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- =========================================
-- 8. 初始化系统配置
-- =========================================
INSERT INTO `t_system_config` (`config_key`, `config_value`, `config_type`, `config_desc`, `status`) VALUES
('minimax.api.key', '', 'string', 'MiniMax API密钥', 1),
('minimax.api.model', 'abab5.5-chat', 'string', 'MiniMax模型名称', 1),
('minimax.api.timeout', '120000', 'number', 'API超时时间(毫秒)', 1),
('system.maintenance', 'false', 'boolean', '系统维护模式', 1),
('chat.max.history.size', '50', 'number', '最大对话历史条数', 1),
('report.export.path', '/exports', 'string', '报表导出路径', 1);

-- =========================================
-- 9. 初始化示例财务数据
-- =========================================

-- 插入月度报表记录
INSERT INTO `t_finance_report` (`report_type`, `report_date`, `report_period`, `company_name`, `status`) VALUES
('monthly', '2024-01-31', '2024-01', '示例公司', 2),
('monthly', '2024-02-29', '2024-02', '示例公司', 2),
('monthly', '2024-03-31', '2024-03', '示例公司', 2);

-- 获取刚插入的报表ID
SET @report_id_1 = (SELECT id FROM t_finance_report WHERE report_period = '2024-01' LIMIT 1);
SET @report_id_2 = (SELECT id FROM t_finance_report WHERE report_period = '2024-02' LIMIT 1);
SET @report_id_3 = (SELECT id FROM t_finance_report WHERE report_period = '2024-03' LIMIT 1);

-- 插入资产负债表数据（2024-01）
INSERT INTO `t_balance_sheet` (`report_id`, `item_code`, `item_name`, `item_value`, `item_order`) VALUES
(@report_id_1, '1001', '货币资金', 5000000.00, 1),
(@report_id_1, '1002', '应收账款', 3000000.00, 2),
(@report_id_1, '1003', '存货', 2000000.00, 3),
(@report_id_1, '1004', '固定资产', 10000000.00, 4),
(@report_id_1, '2001', '应付账款', 4000000.00, 5),
(@report_id_1, '2002', '短期借款', 3000000.00, 6),
(@report_id_1, '3001', '实收资本', 10000000.00, 7),
(@report_id_1, '3002', '未分配利润', 3000000.00, 8);

-- 插入利润表数据（2024-01）
INSERT INTO `t_income_statement` (`report_id`, `item_code`, `item_name`, `item_value`, `item_order`) VALUES
(@report_id_1, '4001', '营业收入', 15000000.00, 1),
(@report_id_1, '4002', '营业成本', 9000000.00, 2),
(@report_id_1, '4003', '销售费用', 500000.00, 3),
(@report_id_1, '4004', '管理费用', 800000.00, 4),
(@report_id_1, '4005', '财务费用', 200000.00, 5),
(@report_id_1, '4006', '净利润', 3500000.00, 6);

-- 插入现金流量表数据（2024-01）
INSERT INTO `t_cash_flow` (`report_id`, `item_code`, `item_name`, `item_value`, `item_order`) VALUES
(@report_id_1, '5001', '销售商品提供劳务收到的现金', 17500000.00, 1),
(@report_id_1, '5002', '购买商品接受劳务支付的现金', 10000000.00, 2),
(@report_id_1, '5003', '支付给职工的现金', 1500000.00, 3),
(@report_id_1, '5004', '支付的各项税费', 2000000.00, 4),
(@report_id_1, '5005', '经营活动现金净流量', 4000000.00, 5);

-- 插入财务指标数据（2024-01）
INSERT INTO `t_financial_indicator` (`report_id`, `indicator_code`, `indicator_name`, `indicator_value`, `unit`) VALUES
(@report_id_1, 'I001', '毛利率', 40.0000, '%'),
(@report_id_1, 'I002', '净利率', 23.3300, '%'),
(@report_id_1, 'I003', '资产负债率', 40.0000, '%'),
(@report_id_1, 'I004', '流动比率', 2.0000, ''),
(@report_id_1, 'I005', '速动比率', 1.5000, ''),
(@report_id_1, 'I006', '净资产收益率', 11.6700, '%');

COMMIT;
