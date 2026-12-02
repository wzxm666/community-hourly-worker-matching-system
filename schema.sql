-- ============================================================
-- 便民钟点工服务匹配管理系统 建库脚本
-- 数据库：MySQL 8.0 / InnoDB / utf8mb4
-- 说明：本脚本可在空库直接执行；支付、实名、健康证均为模拟业务
-- 执行顺序：建库 → 账号与权限 → 字典 → 钟点工 → 居民 → 需求 → 订单 → 运营
-- ============================================================

CREATE DATABASE IF NOT EXISTS `housekeeping_match`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `housekeeping_match`;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------- sys_user：用户表 ----------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `phone` VARCHAR(20) UNIQUE NOT NULL COMMENT '手机号，登录与联系使用',
  `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt 加盐哈希后的口令',
  `nickname` VARCHAR(32) NOT NULL COMMENT '昵称，展示用',
  `avatar` VARCHAR(255) COMMENT '头像地址',
  `gender` TINYINT NOT NULL DEFAULT 0 COMMENT '0 未知 1 男 2 女',
  `role_code` VARCHAR(32) NOT NULL DEFAULT 'RESIDENT' COMMENT '角色编码：RESIDENT/WORKER/ADMIN',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1 正常 0 禁用',
  `last_login_time` DATETIME COMMENT '最近登录时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记，0 未删 1 已删',
  KEY `idx_id` (`id`),
  KEY `idx_phone_status` (`phone`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ---------- sys_role：角色表 ----------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `code` VARCHAR(32) UNIQUE NOT NULL COMMENT '角色编码：RESIDENT / WORKER / ADMIN',
  `name` VARCHAR(32) NOT NULL COMMENT '角色名称',
  `remark` VARCHAR(100) COMMENT '说明',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色表';

-- ---------- sys_user_role：用户角色关联表 ----------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户 ID',
  `role_id` BIGINT UNSIGNED NOT NULL COMMENT '角色 ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
  KEY `idx_id` (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户角色关联表';

-- ---------- sys_permission：权限点表 ----------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `code` VARCHAR(64) UNIQUE NOT NULL COMMENT '权限编码，如 worker:audit',
  `name` VARCHAR(64) NOT NULL COMMENT '权限名称',
  `type` TINYINT NOT NULL DEFAULT 2 COMMENT '1 菜单 2 按钮 3 接口',
  `url` VARCHAR(128) COMMENT '接口路径或前端路由',
  `method` VARCHAR(10) COMMENT 'HTTP 方法',
  `parent_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父级权限 ID，0 为顶级',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序值',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='权限点表';

-- ---------- sys_role_permission：角色权限关联表 ----------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `role_id` BIGINT UNSIGNED NOT NULL COMMENT '角色 ID',
  `permission_id` BIGINT UNSIGNED NOT NULL COMMENT '权限点 ID',
  KEY `idx_id` (`id`),
  UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色权限关联表';

-- ---------- sys_param：系统参数表 ----------
DROP TABLE IF EXISTS `sys_param`;
CREATE TABLE `sys_param` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `param_key` VARCHAR(64) UNIQUE NOT NULL COMMENT '参数键，如 weight.review',
  `param_value` VARCHAR(200) NOT NULL COMMENT '参数值，统一以字符串存储后按类型解析',
  `remark` VARCHAR(200) COMMENT '参数说明',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY `idx_id` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统参数表';

-- ---------- skill：服务项目字典表 ----------
DROP TABLE IF EXISTS `skill`;
CREATE TABLE `skill` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `code` VARCHAR(32) UNIQUE NOT NULL COMMENT '项目编码，如 CLEAN_BASIC',
  `name` VARCHAR(32) NOT NULL COMMENT '项目名称，如“日常保洁”',
  `category` VARCHAR(32) NOT NULL COMMENT '分类：保洁 / 清洗 / 照料 / 烹饪 / 其他',
  `base_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '参考单价（元）',
  `unit` VARCHAR(8) NOT NULL DEFAULT '元/小时' COMMENT '计费单位',
  `description` VARCHAR(200) COMMENT '服务内容说明',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '展示排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1 上架 0 下架',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='服务项目字典表';

-- ---------- worker_profile：钟点工档案表 ----------
DROP TABLE IF EXISTS `worker_profile`;
CREATE TABLE `worker_profile` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT UNSIGNED UNIQUE NOT NULL COMMENT '关联 sys_user',
  `real_name` VARCHAR(32) COMMENT '真实姓名（模拟实名填报）',
  `id_card_no` VARCHAR(64) COMMENT '证件号，加密存储，页面脱敏',
  `id_card_url` VARCHAR(255) COMMENT '证件照片地址',
  `health_cert_no` VARCHAR(64) COMMENT '健康证号（模拟核验）',
  `health_cert_url` VARCHAR(255) COMMENT '健康证图片地址',
  `health_cert_expire` DATE COMMENT '健康证有效期，到期提醒依据',
  `audit_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 待审核 1 通过 2 驳回',
  `audit_remark` VARCHAR(200) COMMENT '审核意见，驳回时必填',
  `audit_time` DATETIME COMMENT '审核时间',
  `audit_admin_id` BIGINT UNSIGNED COMMENT '审核管理员 ID',
  `gender` TINYINT NOT NULL DEFAULT 0 COMMENT '0 未知 1 男 2 女',
  `birth_year` SMALLINT COMMENT '出生年份',
  `work_years` TINYINT NOT NULL DEFAULT 0 COMMENT '从业年限',
  `intro` VARCHAR(500) COMMENT '个人简介',
  `service_lng` DECIMAL(10,6) COMMENT '接单中心点经度',
  `service_lat` DECIMAL(10,6) COMMENT '接单中心点纬度',
  `address` VARCHAR(200) COMMENT '接单中心点地址描述',
  `service_radius` INT NOT NULL DEFAULT 3000 COMMENT '最大服务半径（米）',
  `rating_avg` DECIMAL(3,2) NOT NULL DEFAULT 5.00 COMMENT '平均星级，由评价汇总维护',
  `rating_count` INT NOT NULL DEFAULT 0 COMMENT '评价条数',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '累计接单数',
  `accept_rate` DECIMAL(5,2) NOT NULL DEFAULT 100.00 COMMENT '订单完成率（%）',
  `avg_response_sec` INT NOT NULL DEFAULT 0 COMMENT '平均响应秒数',
  `mock_account` VARCHAR(64) COMMENT '模拟收款账户，仅用于结算记录展示',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY `idx_id` (`id`),
  KEY `idx_audit` (`audit_status`, `health_cert_expire`),
  KEY `idx_radius` (`service_lng`, `service_lat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='钟点工档案表';

-- ---------- worker_skill：钟点工技能表 ----------
DROP TABLE IF EXISTS `worker_skill`;
CREATE TABLE `worker_skill` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `worker_id` BIGINT UNSIGNED NOT NULL COMMENT '钟点工档案 ID',
  `skill_id` BIGINT UNSIGNED NOT NULL COMMENT '服务项目 ID',
  `skill_level` TINYINT NOT NULL DEFAULT 1 COMMENT '1 初级 2 中级 3 高级',
  `cert_url` VARCHAR(255) COMMENT '相关证书图片',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`),
  UNIQUE KEY `uk_worker_skill` (`worker_id`, `skill_id`),
  KEY `idx_skill` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='钟点工技能表';

-- ---------- worker_schedule：可服务时段表 ----------
DROP TABLE IF EXISTS `worker_schedule`;
CREATE TABLE `worker_schedule` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `worker_id` BIGINT UNSIGNED NOT NULL COMMENT '钟点工档案 ID',
  `weekday` TINYINT NOT NULL COMMENT '1—7 表示周一至周日',
  `start_time` TIME NOT NULL COMMENT '时段开始',
  `end_time` TIME NOT NULL COMMENT '时段结束，须大于开始',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1 生效 0 停用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`),
  KEY `idx_worker_week` (`worker_id`, `weekday`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='可服务时段表';

-- ---------- resident_address：居民地址表 ----------
DROP TABLE IF EXISTS `resident_address`;
CREATE TABLE `resident_address` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '居民用户 ID',
  `contact_name` VARCHAR(32) NOT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `region` VARCHAR(64) NOT NULL COMMENT '行政区/小区',
  `detail` VARCHAR(200) NOT NULL COMMENT '门牌号等详细地址',
  `lng` DECIMAL(10,6) NOT NULL COMMENT '经度',
  `lat` DECIMAL(10,6) NOT NULL COMMENT '纬度',
  `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '1 默认地址',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  KEY `idx_id` (`id`),
  KEY `idx_user_default` (`user_id`, `is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='居民地址表';

-- ---------- demand：需求单表 ----------
DROP TABLE IF EXISTS `demand`;
CREATE TABLE `demand` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `demand_no` VARCHAR(32) UNIQUE NOT NULL COMMENT '需求单号，如 XQ202611230001',
  `resident_id` BIGINT UNSIGNED NOT NULL COMMENT '发布人（居民）',
  `title` VARCHAR(100) NOT NULL COMMENT '需求标题',
  `description` VARCHAR(500) COMMENT '补充说明',
  `address_id` BIGINT UNSIGNED NOT NULL COMMENT '服务地址',
  `lng` DECIMAL(10,6) NOT NULL COMMENT '服务地点经度（冗余自地址）',
  `lat` DECIMAL(10,6) NOT NULL COMMENT '服务地点纬度',
  `service_start` DATETIME NOT NULL COMMENT '期望服务开始时间',
  `service_end` DATETIME NOT NULL COMMENT '期望服务结束时间',
  `duration_hours` DECIMAL(4,1) NOT NULL COMMENT '预计时长（小时）',
  `budget` DECIMAL(10,2) COMMENT '预算金额',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 待推荐 1 已接单 2 服务中 3 已完成 4 已取消 5 已过期',
  `expire_time` DATETIME COMMENT '接单截止时间，超时置为已过期',
  `cancel_reason` VARCHAR(200) COMMENT '取消原因',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY `idx_id` (`id`),
  KEY `idx_resident_status` (`resident_id`, `status`),
  KEY `idx_status_skill` (`status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='需求单表';

-- ---------- demand_skill：需求技能表 ----------
DROP TABLE IF EXISTS `demand_skill`;
CREATE TABLE `demand_skill` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `demand_id` BIGINT UNSIGNED NOT NULL COMMENT '需求单 ID',
  `skill_id` BIGINT UNSIGNED NOT NULL COMMENT '服务项目 ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`),
  UNIQUE KEY `uk_demand_skill` (`demand_id`, `skill_id`),
  KEY `idx_skill` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='需求技能表';

-- ---------- match_record：匹配记录表 ----------
DROP TABLE IF EXISTS `match_record`;
CREATE TABLE `match_record` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `demand_id` BIGINT UNSIGNED NOT NULL COMMENT '需求单 ID',
  `worker_id` BIGINT UNSIGNED NOT NULL COMMENT '候选钟点工档案 ID',
  `total_score` DECIMAL(6,2) NOT NULL COMMENT '加权总分',
  `score_review` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '评价维度得分',
  `score_finish` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '完成率维度得分',
  `score_response` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '响应速度维度得分',
  `score_price` DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '价格匹配度得分',
  `rank_no` INT NOT NULL COMMENT '本次排名，从 1 开始',
  `is_selected` TINYINT NOT NULL DEFAULT 0 COMMENT '1 表示被居民选中',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  KEY `idx_id` (`id`),
  KEY `idx_demand_rank` (`demand_id`, `rank_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='匹配记录表';

-- ---------- service_order：订单表 ----------
DROP TABLE IF EXISTS `service_order`;
CREATE TABLE `service_order` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `order_no` VARCHAR(32) UNIQUE NOT NULL COMMENT '订单号，如 DD202611230001',
  `demand_id` BIGINT UNSIGNED UNIQUE NOT NULL COMMENT '来源需求单，一单一需求',
  `resident_id` BIGINT UNSIGNED NOT NULL COMMENT '居民用户 ID',
  `worker_id` BIGINT UNSIGNED NOT NULL COMMENT '钟点工档案 ID',
  `skill_id` BIGINT UNSIGNED NOT NULL COMMENT '主服务项目',
  `service_start` DATETIME NOT NULL COMMENT '服务开始时间',
  `service_end` DATETIME NOT NULL COMMENT '服务结束时间',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额（元）',
  `platform_fee` DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '平台抽成（模拟）',
  `worker_income` DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '钟点工实得（模拟）',
  `pay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 未支付 1 已支付 2 已退款',
  `order_status` TINYINT NOT NULL DEFAULT 1 COMMENT '1 待支付 2 待服务 3 服务中 4 已完成 5 已取消 6 退款中',
  `cancel_by` TINYINT COMMENT '1 居民 2 钟点工 3 管理员',
  `cancel_reason` VARCHAR(200) COMMENT '取消原因',
  `accept_time` DATETIME COMMENT '接单时间，响应速度统计依据',
  `finish_time` DATETIME COMMENT '服务完成时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY `idx_id` (`id`),
  KEY `idx_worker_status` (`worker_id`, `order_status`),
  KEY `idx_resident_status` (`resident_id`, `order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';

-- ---------- payment_record：支付流水表 ----------
DROP TABLE IF EXISTS `payment_record`;
CREATE TABLE `payment_record` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `pay_no` VARCHAR(32) UNIQUE NOT NULL COMMENT '支付流水号，如 PAY202611230001',
  `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单 ID',
  `payer_id` BIGINT UNSIGNED NOT NULL COMMENT '付款人用户 ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  `channel` TINYINT NOT NULL COMMENT '1 微信模拟 2 支付宝模拟 3 余额模拟',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 待支付 1 成功 2 失败 3 已退款',
  `mock_trade_no` VARCHAR(64) COMMENT '模拟第三方交易号',
  `pay_time` DATETIME COMMENT '支付时间',
  `refund_time` DATETIME COMMENT '退款时间',
  `remark` VARCHAR(100) COMMENT '备注，界面提示“模拟支付”',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`),
  KEY `idx_order` (`order_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='支付流水表';

-- ---------- settlement_record：结算记录表 ----------
DROP TABLE IF EXISTS `settlement_record`;
CREATE TABLE `settlement_record` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `settle_no` VARCHAR(32) UNIQUE NOT NULL COMMENT '结算单号',
  `worker_id` BIGINT UNSIGNED NOT NULL COMMENT '钟点工档案 ID',
  `order_id` BIGINT UNSIGNED NOT NULL COMMENT '订单 ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '结算金额（钟点工实得）',
  `platform_fee` DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '平台抽成',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 待结算 1 已结算',
  `settle_time` DATETIME COMMENT '结算时间',
  `remark` VARCHAR(100) COMMENT '备注',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`),
  KEY `idx_worker_status` (`worker_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='结算记录表';

-- ---------- review：评价表 ----------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `order_id` BIGINT UNSIGNED UNIQUE NOT NULL COMMENT '订单 ID',
  `resident_id` BIGINT UNSIGNED NOT NULL COMMENT '评价人',
  `worker_id` BIGINT UNSIGNED NOT NULL COMMENT '被评价钟点工',
  `score` TINYINT NOT NULL COMMENT '1—5 星',
  `content` VARCHAR(300) COMMENT '文字评价',
  `tags` VARCHAR(100) COMMENT '标签，逗号分隔，如“准时,细致”',
  `is_anonymous` TINYINT NOT NULL DEFAULT 0 COMMENT '1 匿名展示',
  `reply_content` VARCHAR(200) COMMENT '钟点工回复',
  `reply_time` DATETIME COMMENT '回复时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  KEY `idx_id` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评价表';

-- ---------- complaint：投诉表 ----------
DROP TABLE IF EXISTS `complaint`;
CREATE TABLE `complaint` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `complaint_no` VARCHAR(32) UNIQUE NOT NULL COMMENT '投诉单号',
  `order_id` BIGINT UNSIGNED NOT NULL COMMENT '关联订单',
  `resident_id` BIGINT UNSIGNED COMMENT '投诉方（居民）',
  `worker_id` BIGINT UNSIGNED COMMENT '被投诉钟点工',
  `type` TINYINT NOT NULL COMMENT '1 服务态度 2 服务质量 3 乱收费 4 爽约 5 其他',
  `content` VARCHAR(500) NOT NULL COMMENT '投诉描述',
  `images` VARCHAR(500) COMMENT '凭证图片，逗号分隔',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 待处理 1 处理中 2 已处理 3 已关闭',
  `result` VARCHAR(300) COMMENT '处理结果',
  `handler_id` BIGINT UNSIGNED COMMENT '处理人（管理员）',
  `handle_time` DATETIME COMMENT '处理时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`),
  KEY `idx_status` (`status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投诉表';

-- ---------- notice：公告表 ----------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '正文',
  `type` TINYINT NOT NULL DEFAULT 1 COMMENT '1 公告 2 轮播 3 帮助说明',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0 下架 1 发布',
  `publish_time` DATETIME COMMENT '发布时间，支持定时',
  `admin_id` BIGINT UNSIGNED COMMENT '发布人',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_id` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公告表';

-- ---------- ops_log：操作日志表 ----------
DROP TABLE IF EXISTS `ops_log`;
CREATE TABLE `ops_log` (
  `id` BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT UNSIGNED COMMENT '操作人 ID',
  `role_code` VARCHAR(32) COMMENT '操作人角色编码',
  `module` VARCHAR(32) NOT NULL COMMENT '模块，如 worker_audit',
  `action` VARCHAR(32) NOT NULL COMMENT '动作，如 APPROVE / REJECT / LOGIN',
  `target_id` BIGINT UNSIGNED COMMENT '操作对象 ID',
  `detail` VARCHAR(500) COMMENT '操作详情',
  `ip` VARCHAR(45) COMMENT '客户端 IP',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  KEY `idx_id` (`id`),
  KEY `idx_user_time` (`user_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';

-- ---------- 外键约束 ----------
ALTER TABLE `sys_user_role` ADD CONSTRAINT `fk_sys_user_role_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`);
ALTER TABLE `sys_user_role` ADD CONSTRAINT `fk_sys_user_role_role_id` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`);
ALTER TABLE `sys_role_permission` ADD CONSTRAINT `fk_sys_role_permission_role_id` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`);
ALTER TABLE `sys_role_permission` ADD CONSTRAINT `fk_sys_role_permission_permission_id` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`);
ALTER TABLE `worker_profile` ADD CONSTRAINT `fk_worker_profile_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`);
ALTER TABLE `worker_skill` ADD CONSTRAINT `fk_worker_skill_worker_id` FOREIGN KEY (`worker_id`) REFERENCES `worker_profile` (`id`);
ALTER TABLE `worker_skill` ADD CONSTRAINT `fk_worker_skill_skill_id` FOREIGN KEY (`skill_id`) REFERENCES `skill` (`id`);
ALTER TABLE `worker_schedule` ADD CONSTRAINT `fk_worker_schedule_worker_id` FOREIGN KEY (`worker_id`) REFERENCES `worker_profile` (`id`);
ALTER TABLE `resident_address` ADD CONSTRAINT `fk_resident_address_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`);
ALTER TABLE `demand` ADD CONSTRAINT `fk_demand_resident_id` FOREIGN KEY (`resident_id`) REFERENCES `sys_user` (`id`);
ALTER TABLE `demand` ADD CONSTRAINT `fk_demand_address_id` FOREIGN KEY (`address_id`) REFERENCES `resident_address` (`id`);
ALTER TABLE `demand_skill` ADD CONSTRAINT `fk_demand_skill_demand_id` FOREIGN KEY (`demand_id`) REFERENCES `demand` (`id`);
ALTER TABLE `demand_skill` ADD CONSTRAINT `fk_demand_skill_skill_id` FOREIGN KEY (`skill_id`) REFERENCES `skill` (`id`);
ALTER TABLE `match_record` ADD CONSTRAINT `fk_match_record_demand_id` FOREIGN KEY (`demand_id`) REFERENCES `demand` (`id`);
ALTER TABLE `match_record` ADD CONSTRAINT `fk_match_record_worker_id` FOREIGN KEY (`worker_id`) REFERENCES `worker_profile` (`id`);
ALTER TABLE `service_order` ADD CONSTRAINT `fk_service_order_demand_id` FOREIGN KEY (`demand_id`) REFERENCES `demand` (`id`);
ALTER TABLE `service_order` ADD CONSTRAINT `fk_service_order_resident_id` FOREIGN KEY (`resident_id`) REFERENCES `sys_user` (`id`);
ALTER TABLE `service_order` ADD CONSTRAINT `fk_service_order_worker_id` FOREIGN KEY (`worker_id`) REFERENCES `worker_profile` (`id`);
ALTER TABLE `service_order` ADD CONSTRAINT `fk_service_order_skill_id` FOREIGN KEY (`skill_id`) REFERENCES `skill` (`id`);
ALTER TABLE `payment_record` ADD CONSTRAINT `fk_payment_record_order_id` FOREIGN KEY (`order_id`) REFERENCES `service_order` (`id`);
ALTER TABLE `payment_record` ADD CONSTRAINT `fk_payment_record_payer_id` FOREIGN KEY (`payer_id`) REFERENCES `sys_user` (`id`);
ALTER TABLE `settlement_record` ADD CONSTRAINT `fk_settlement_record_worker_id` FOREIGN KEY (`worker_id`) REFERENCES `worker_profile` (`id`);
ALTER TABLE `settlement_record` ADD CONSTRAINT `fk_settlement_record_order_id` FOREIGN KEY (`order_id`) REFERENCES `service_order` (`id`);
ALTER TABLE `review` ADD CONSTRAINT `fk_review_order_id` FOREIGN KEY (`order_id`) REFERENCES `service_order` (`id`);
ALTER TABLE `review` ADD CONSTRAINT `fk_review_resident_id` FOREIGN KEY (`resident_id`) REFERENCES `sys_user` (`id`);
ALTER TABLE `review` ADD CONSTRAINT `fk_review_worker_id` FOREIGN KEY (`worker_id`) REFERENCES `worker_profile` (`id`);
ALTER TABLE `complaint` ADD CONSTRAINT `fk_complaint_order_id` FOREIGN KEY (`order_id`) REFERENCES `service_order` (`id`);
ALTER TABLE `ops_log` ADD CONSTRAINT `fk_ops_log_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`);

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 初始化数据
-- ============================================================

INSERT INTO `sys_role` (`code`, `name`, `remark`) VALUES
  ('RESIDENT', '居民用户', '发布需求、下单、评价'),
  ('WORKER', '钟点工', '接单、履约、查看收入'),
  ('ADMIN', '平台管理员', '审核、调度、统计、权限管理');

INSERT INTO `sys_permission` (`code`, `name`, `type`, `url`, `method`, `parent_id`, `sort`) VALUES
  ('user:list', '用户管理', 1, '/api/v1/admin/users', 'GET', 0, 0),
  ('worker:audit', '资质审核', 2, '/api/v1/admin/workers/{id}/audit', 'PUT', 0, 0),
  ('demand:list', '需求管理', 1, '/api/v1/admin/demands', 'GET', 0, 0),
  ('order:dispatch', '订单调度', 2, '/api/v1/admin/orders/{id}/dispatch', 'PUT', 0, 0),
  ('complaint:handle', '投诉处理', 2, '/api/v1/admin/complaints/{id}/handle', 'PUT', 0, 0),
  ('notice:publish', '公告发布', 2, '/api/v1/admin/notices', 'POST', 0, 0),
  ('stats:view', '统计看板', 1, '/api/v1/admin/stats/overview', 'GET', 0, 0),
  ('rbac:manage', '权限管理', 1, '/api/v1/admin/roles', 'GET', 0, 0);

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
  SELECT 3, p.id FROM `sys_permission` p;

INSERT INTO `skill` (`code`, `name`, `category`, `base_price`, `unit`, `description`, `sort`) VALUES
  ('CLEAN_BASIC', '日常保洁', '保洁', 45.00, '元/小时', '日常保洁服务', 0),
  ('CLEAN_DEEP', '深度保洁', '保洁', 65.00, '元/小时', '深度保洁服务', 0),
  ('CLEAN_GLASS', '玻璃门窗清洁', '保洁', 55.00, '元/小时', '玻璃门窗清洁服务', 0),
  ('WASH_HOME', '家电清洗', '清洗', 80.00, '元/小时', '家电清洗服务', 0),
  ('WASH_CLOTHES', '衣物洗涤整理', '清洗', 35.00, '元/小时', '衣物洗涤整理服务', 0),
  ('COOK_MEAL', '做饭与餐具清洁', '烹饪', 50.00, '元/小时', '做饭与餐具清洁服务', 0),
  ('CARE_ELDER', '老人陪护照料', '照料', 60.00, '元/小时', '老人陪护照料服务', 0),
  ('CARE_CHILD', '儿童看护', '照料', 55.00, '元/小时', '儿童看护服务', 0),
  ('CARE_PET', '宠物照护', '其他', 40.00, '元/小时', '宠物照护服务', 0),
  ('MOVE_HELP', '搬家协助', '其他', 70.00, '元/小时', '搬家协助服务', 0);

INSERT INTO `sys_param` (`param_key`, `param_value`, `remark`) VALUES
  ('weight.review', '40', '评价权重%'),
  ('weight.finish', '25', '完成率权重%'),
  ('weight.response', '20', '响应速度权重%'),
  ('weight.price', '15', '价格匹配度权重%'),
  ('recommend.topN', '10', '推荐条数'),
  ('order.platform.fee.rate', '10', '平台抽成%'),
  ('demand.expire.minutes', '120', '需求超时分钟'),
  ('health.cert.warn.days', '30', '健康证提醒天数');

-- 演示账号（口令均为 123456，BCrypt 哈希，仅用于教学演示）
INSERT INTO `sys_user` (`phone`, `password`, `nickname`, `gender`, `role_code`, `status`) VALUES
  ('13800000001', '$2a$10$1/.H9NgGBDnrxt6KdBfWaO2CFU6DN6m2tOpYwkSf4N/tH8l6eQHVG', '演示居民01', 2, 'RESIDENT', 1),
  ('13800000002', '$2a$10$1/.H9NgGBDnrxt6KdBfWaO2CFU6DN6m2tOpYwkSf4N/tH8l6eQHVG', '演示钟点工01', 1, 'WORKER', 1),
  ('13800000000', '$2a$10$1/.H9NgGBDnrxt6KdBfWaO2CFU6DN6m2tOpYwkSf4N/tH8l6eQHVG', '演示管理员', 0, 'ADMIN', 1);

INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1), (2, 2), (3, 3);

INSERT INTO `worker_profile` (`user_id`, `real_name`, `audit_status`, `work_years`, `intro`,
  `service_lng`, `service_lat`, `service_radius`)
VALUES (2, '演示钟点工', 1, 3, '熟悉日常保洁与家电清洗', 113.264385, 23.129112, 3000);

INSERT INTO `worker_skill` (`worker_id`, `skill_id`, `skill_level`) VALUES (1, 1, 2), (1, 4, 1);

INSERT INTO `notice` (`title`, `content`, `type`, `status`, `publish_time`) VALUES
  ('平台上线公告', '本平台支付、实名与健康证均为模拟流程，不涉及真实资金与官方核验。', 1, 1, NOW());

-- ============================================================
-- 说明：所有支付、退款、结算均为模拟数据，字段 remark 明确标注“模拟”
-- ============================================================
