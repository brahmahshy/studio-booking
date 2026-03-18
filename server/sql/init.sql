-- =============================================
-- 摄影棚预约小程序 - 初始化SQL脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS studio_booking DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE studio_booking;

-- =============================================
-- 用户表
-- =============================================
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信openid',
  `unionid` VARCHAR(64) DEFAULT NULL COMMENT '微信unionid',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `password` VARCHAR(100) DEFAULT NULL COMMENT '密码(Bcrypt加密)',
  `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色:0-用户,1-摄影师,2-管理员',
  `member_level` TINYINT NOT NULL DEFAULT 0 COMMENT '会员等级:0-普通,1-银卡,2-金卡,3-黑卡',
  `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
  `points` INT NOT NULL DEFAULT 0 COMMENT '积分',
  `is_blacklisted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否黑名单:0-否,1-是',
  `referral_code` VARCHAR(20) DEFAULT NULL COMMENT '邀请码',
  `referrer_id` BIGINT DEFAULT NULL COMMENT '上级用户ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_referral_code` (`referral_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 场景表
-- =============================================
CREATE TABLE IF NOT EXISTS `studio` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(100) NOT NULL COMMENT '场景名称',
  `category` VARCHAR(50) NOT NULL COMMENT '分类',
  `description` TEXT COMMENT '描述',
  `images` TEXT COMMENT '图片列表(JSON数组)',
  `video` VARCHAR(500) DEFAULT NULL COMMENT '视频URL',
  `price_hour` DECIMAL(10,2) NOT NULL COMMENT '每小时价格',
  `price_day` DECIMAL(10,2) DEFAULT NULL COMMENT '每天价格',
  `capacity` INT NOT NULL DEFAULT 1 COMMENT '容纳人数',
  `address` VARCHAR(200) DEFAULT NULL COMMENT '地址',
  `latitude` DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
  `longitude` DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
  `open_time` VARCHAR(50) DEFAULT NULL COMMENT '营业时间',
  `equipment` TEXT COMMENT '设备列表(JSON数组)',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-下架,1-上架',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场景表';

-- =============================================
-- 预约表
-- =============================================
CREATE TABLE IF NOT EXISTS `booking` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `studio_id` BIGINT NOT NULL COMMENT '场景ID',
  `booking_date` DATE NOT NULL COMMENT '预约日期',
  `time_start` VARCHAR(10) NOT NULL COMMENT '开始时间(09:00)',
  `time_end` VARCHAR(10) NOT NULL COMMENT '结束时间(11:00)',
  `type` VARCHAR(50) DEFAULT NULL COMMENT '拍摄类型',
  `people_count` INT NOT NULL DEFAULT 1 COMMENT '拍摄人数',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态:0-待审核,1-已通过,2-已拒绝,3-已完成,4-已取消',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_studio_id` (`studio_id`),
  KEY `idx_booking_date` (`booking_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约表';

-- =============================================
-- 订单表
-- =============================================
CREATE TABLE IF NOT EXISTS `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `booking_id` BIGINT DEFAULT NULL COMMENT '预约ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
  `deposit_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '定金金额',
  `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式:WECHAT',
  `payment_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态:0-待支付,1-已支付,2-已退款',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `refund_status` TINYINT NOT NULL DEFAULT 0 COMMENT '退款状态:0-无,1-申请中,2-已处理,3-已拒绝',
  `refund_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '退款金额',
  `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
  `trade_no` VARCHAR(100) DEFAULT NULL COMMENT '微信订单号',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_booking_id` (`booking_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_payment_status` (`payment_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- =============================================
-- 会员卡表
-- =============================================
CREATE TABLE IF NOT EXISTS `member_card` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(50) NOT NULL COMMENT '会员卡名称',
  `level` TINYINT NOT NULL COMMENT '等级:0-普通,1-银卡,2-金卡,3-黑卡',
  `discount` DECIMAL(3,2) NOT NULL COMMENT '折扣:0.90=9折',
  `price` DECIMAL(10,2) NOT NULL COMMENT '年费价格',
  `benefits` TEXT COMMENT '权益说明(JSON)',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-下架,1-上架',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员卡表';

-- =============================================
-- 优惠券表
-- =============================================
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
  `type` TINYINT NOT NULL COMMENT '类型:1-满减,2-折扣',
  `value` DECIMAL(10,2) NOT NULL COMMENT '面值/折扣',
  `min_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '最低消费',
  `total_count` INT NOT NULL COMMENT '发放总量',
  `used_count` INT NOT NULL DEFAULT 0 COMMENT '已使用数量',
  `valid_from` DATETIME NOT NULL COMMENT '有效期开始',
  `valid_to` DATETIME NOT NULL COMMENT '有效期结束',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- =============================================
-- 用户优惠券关联表
-- =============================================
CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态:0-未使用,1-已使用,2-已过期',
  `used_time` DATETIME DEFAULT NULL COMMENT '使用时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- =============================================
-- 评价表
-- =============================================
CREATE TABLE IF NOT EXISTS `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `booking_id` BIGINT NOT NULL COMMENT '预约ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `studio_id` BIGINT NOT NULL COMMENT '场景ID',
  `rating` TINYINT NOT NULL COMMENT '评分1-5',
  `content` TEXT COMMENT '评价内容',
  `images` TEXT COMMENT '图片(JSON数组)',
  `reply` TEXT COMMENT '商家回复',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-隐藏,1-显示',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_studio_id` (`studio_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- =============================================
-- 分销记录表
-- =============================================
CREATE TABLE IF NOT EXISTS `affiliate_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '分销员ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `commission` DECIMAL(10,2) NOT NULL COMMENT '佣金金额',
  `rate` DECIMAL(5,2) NOT NULL COMMENT '佣金比例',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态:0-待结算,1-已结算,2-已提现',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分销记录表';

-- =============================================
-- 会员交易记录表
-- =============================================
CREATE TABLE IF NOT EXISTS `member_transaction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `member_card_id` BIGINT DEFAULT NULL COMMENT '会员卡ID',
  `type` TINYINT NOT NULL COMMENT '类型:1-充值,2-消费,3-退款',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
  `balance` DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
  `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员交易记录表';

-- =============================================
-- 系统配置表
-- =============================================
CREATE TABLE IF NOT EXISTS `system_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `config_key` VARCHAR(50) NOT NULL COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '说明',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- =============================================
-- 插入初始管理员账号 (密码: admin123, Bcrypt加密)
-- =============================================
INSERT INTO `user` (`nickname`, `phone`, `password`, `role`, `member_level`, `balance`, `points`, `is_blacklisted`, `referral_code`) 
VALUES ('管理员', '13800000000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 2, 0, 0.00, 0, 0, 'ADMIN001');

-- =============================================
-- 插入示例场景数据
-- =============================================
INSERT INTO `studio` (`name`, `category`, `description`, `images`, `price_hour`, `price_day`, `capacity`, `address`, `open_time`, `equipment`, `status`, `sort`) VALUES
('复古胶片棚', '室内', '充满复古氛围的摄影棚，适合人像、写真、婚纱拍摄', '["https://picsum.photos/800/600?random=1"]', 168.00, 1200.00, 8, '朝阳区建国路88号', '09:00-22:00', '["神牛闪光灯", "反光板", "柔光箱", "背景纸"]', 1, 1),
('绿幕棚', '绿幕', '专业绿幕拍摄棚，适合电商产品图、视频抠像', '["https://picsum.photos/800/600?random=2"]', 88.00, 600.00, 5, '朝阳区建国路88号', '09:00-22:00', '["绿幕背景", "专业灯光", "抠像设备"]', 1, 2),
('纯白无影棚', '室内', '纯白背景无影棚，适合电商产品、证件照', '["https://picsum.photos/800/600?random=3"]', 200.00, 1500.00, 10, '朝阳区建国路88号', '09:00-22:00', '["无影墙", "专业灯光", "产品台"]', 1, 3),
('天台花园', '室外', '露天花园场景，适合婚纱、情侣写真', '["https://picsum.photos/800/600?random=4"]', 288.00, 2000.00, 15, '朝阳区建国路88号', '09:00-20:00', '["花架", "秋千", "遮阳伞"]', 1, 4),
('水晶宫', '主题', '梦幻水晶主题场景，适合公主风、梦幻写真', '["https://picsum.photos/800/600?random=5"]', 368.00, 2500.00, 6, '朝阳区建国路88号', '09:00-22:00', '["水晶装饰", "LED灯带", "豪华道具"]', 1, 5);

-- =============================================
-- 插入示例会员卡
-- =============================================
INSERT INTO `member_card` (`name`, `level`, `discount`, `price`, `benefits`, `status`, `sort`) VALUES
('银卡会员', 1, 0.90, 99.00, '["9折优惠", "优先预约", "专属客服"]', 1, 1),
('金卡会员', 2, 0.80, 299.00, '["8折优惠", "优先预约", "专属客服", "免费道具使用"]', 1, 2),
('黑卡会员', 3, 0.70, 599.00, '["7折优惠", "优先预约", "专属客服", "免费道具使用", "免费场景升级"]', 1, 3);

-- =============================================
-- 插入示例优惠券
-- =============================================
INSERT INTO `coupon` (`name`, `type`, `value`, `min_amount`, `total_count`, `used_count`, `valid_from`, `valid_to`, `status`) VALUES
('新人专享券', 1, 20.00, 100.00, 1000, 0, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
('满200减30券', 1, 30.00, 200.00, 500, 0, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
('9折折扣券', 2, 0.90, 0.00, 200, 0, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1);

-- =============================================
-- 插入系统配置
-- =============================================
INSERT INTO `system_config` (`config_key`, `config_value`, `description`) VALUES
('payment_deposit_mode', 'false', '支付模式: false-全款, true-定金'),
('payment_deposit_ratio', '0.3', '定金比例'),
('affiliate_default_rate', '0.1', '默认分销佣金比例'),
('site_name', '零点摄影棚', '站点名称'),
('site_phone', '400-888-8888', '联系电话');

-- =============================================
-- 完成
-- =============================================
SELECT '数据库初始化完成!' AS result;
