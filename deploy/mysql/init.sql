-- 衣查查（yichacha）MySQL 8.0 初始化建表脚本
-- 字符集：utf8mb4，支持多租户逻辑隔离、一期统一定价、二期 SKU 独立价与搭配组合定价

CREATE DATABASE IF NOT EXISTS `yichacha`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `yichacha`;

-- 1. 商户表（租户主表）
CREATE TABLE IF NOT EXISTS `merchants` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商户ID（租户ID）',
  `name` VARCHAR(100) NOT NULL COMMENT '商户/档口名称',
  `code` VARCHAR(50) NOT NULL COMMENT '商户唯一编码',
  `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(30) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '档口/门店地址',
  `logo_url` VARCHAR(500) DEFAULT NULL COMMENT '店铺Logo（报价单展示）',
  `quote_footer` VARCHAR(255) DEFAULT '感谢惠顾，价格以当日沟通为准' COMMENT '报价单底部说明',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE | DISABLED',
  `expire_at` DATETIME NOT NULL COMMENT '服务到期时间',
  `max_garments` INT NOT NULL DEFAULT 2000 COMMENT '最大服饰录入数',
  `max_staff` INT NOT NULL DEFAULT 10 COMMENT '最大员工数',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '平台备注',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchants_code` (`code`),
  KEY `idx_merchants_status_expire` (`status`, `expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户表';

-- 2. 用户表（平台管理员 + 商户老板 + 商户店员）
CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT DEFAULT NULL COMMENT '所属商户ID，平台管理员为NULL',
  `username` VARCHAR(64) NOT NULL COMMENT '登录账号（支持手机号/用户名）',
  `password_hash` VARCHAR(128) NOT NULL COMMENT 'BCrypt密码哈希',
  `nickname` VARCHAR(64) NOT NULL COMMENT '姓名/昵称',
  `phone` VARCHAR(30) DEFAULT NULL COMMENT '手机号',
  `role` VARCHAR(32) NOT NULL COMMENT 'PLATFORM_ADMIN | MERCHANT_OWNER | MERCHANT_STAFF',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE | DISABLED',
  `last_login_at` DATETIME DEFAULT NULL COMMENT '最近登录时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`),
  KEY `idx_users_merchant_role` (`merchant_id`, `role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 3. 服饰分类表（商户自定义）
CREATE TABLE IF NOT EXISTS `categories` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT NOT NULL COMMENT '租户ID',
  `name` VARCHAR(64) NOT NULL COMMENT '分类名称（如：连衣裙、上衣、牛仔裤）',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号（越小越靠前）',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_categories_merchant_sort` (`merchant_id`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服饰分类表';

-- 4. 服饰主表（SPU，一期统一定价直接落在主表）
CREATE TABLE IF NOT EXISTS `garments` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT NOT NULL COMMENT '租户ID',
  `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
  `style_no` VARCHAR(64) NOT NULL COMMENT '款号（商户内唯一）',
  `name` VARCHAR(128) NOT NULL COMMENT '服饰名称',
  `pinyin` VARCHAR(128) DEFAULT '' COMMENT '名称拼音首字母（便于极速检索）',
  `barcode` VARCHAR(64) DEFAULT NULL COMMENT '吊牌条码/二维码',
  `season` VARCHAR(32) DEFAULT NULL COMMENT '季节：春/夏/秋/冬/四季',
  `fabric` VARCHAR(128) DEFAULT NULL COMMENT '面料成分',
  `colors` VARCHAR(255) DEFAULT NULL COMMENT '可选颜色摘要（逗号分隔，如：黑色,米白,卡其）',
  `sizes` VARCHAR(255) DEFAULT NULL COMMENT '可选尺码摘要（逗号分隔，如：S,M,L,XL）',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '主图URL',
  `images_json` JSON DEFAULT NULL COMMENT '全部图片URL数组',
  `tags_json` JSON DEFAULT NULL COMMENT '标签数组（如：["爆款","新款"]）',
  `pricing_mode` VARCHAR(24) NOT NULL DEFAULT 'UNIFIED' COMMENT 'UNIFIED(统一定价) | SKU_OVERRIDE(SKU独立价)',
  `cost_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '拿货/成本价（仅商户老板可见）',
  `wholesale_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '批发/拿货报价',
  `retail_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '对外零售报价',
  `floor_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '最低底价',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '卖点/版型/尺码建议备注',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ON_SALE' COMMENT 'ON_SALE | OFF_SALE',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_garments_merchant_style` (`merchant_id`, `style_no`, `deleted`),
  KEY `idx_garments_merchant_status` (`merchant_id`, `status`),
  KEY `idx_garments_merchant_category` (`merchant_id`, `category_id`),
  KEY `idx_garments_merchant_barcode` (`merchant_id`, `barcode`),
  KEY `idx_garments_merchant_pinyin` (`merchant_id`, `pinyin`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服饰主表（SPU）';

-- 5. 服饰 SKU 规格表（二期扩展：颜色/尺码独立定价与库存；一期价格字段留NULL自动继承主表统一定价）
CREATE TABLE IF NOT EXISTS `garment_skus` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT NOT NULL COMMENT '租户ID',
  `garment_id` BIGINT NOT NULL COMMENT '所属服饰ID',
  `sku_code` VARCHAR(64) DEFAULT NULL COMMENT 'SKU编码',
  `color` VARCHAR(50) DEFAULT NULL COMMENT '颜色',
  `size` VARCHAR(50) DEFAULT NULL COMMENT '尺码',
  `specs_json` JSON DEFAULT NULL COMMENT '扩展规格JSON',
  `cost_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '独立成本价（NULL则继承SPU）',
  `wholesale_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '独立批发价（NULL则继承SPU）',
  `retail_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '独立零售价（NULL则继承SPU）',
  `floor_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '独立底价（NULL则继承SPU）',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存（后期进销存扩展）',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_skus_merchant_garment` (`merchant_id`, `garment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服饰SKU规格与独立定价表';

-- 6. 搭配组合定价表（二期预留：如上衣+裤子组合一口价或套餐价）
CREATE TABLE IF NOT EXISTS `price_bundles` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT NOT NULL COMMENT '租户ID',
  `name` VARCHAR(100) NOT NULL COMMENT '搭配名称（如：春季气质两件套）',
  `bundle_type` VARCHAR(24) NOT NULL DEFAULT 'FIXED_PRICE' COMMENT 'FIXED_PRICE(组合一口价) | DISCOUNT(组合立减)',
  `bundle_price` DECIMAL(10, 2) NOT NULL COMMENT '组合价或立减金额',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE | INACTIVE',
  `remark` VARCHAR(255) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_bundles_merchant_status` (`merchant_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='SKU搭配组合定价表';

-- 7. 搭配组合明细表（二期预留）
CREATE TABLE IF NOT EXISTS `price_bundle_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT NOT NULL COMMENT '租户ID',
  `bundle_id` BIGINT NOT NULL COMMENT '组合ID',
  `garment_id` BIGINT NOT NULL COMMENT '服饰ID',
  `sku_id` BIGINT DEFAULT NULL COMMENT '指定SKU ID（NULL表示该款任意规格均可）',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '搭配所需件数',
  PRIMARY KEY (`id`),
  KEY `idx_bundle_items_merchant_bundle` (`merchant_id`, `bundle_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='搭配组合明细表';

-- 8. 报价单记录表（保存每次给顾客生成的报价快照）
CREATE TABLE IF NOT EXISTS `quote_records` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT NOT NULL COMMENT '租户ID',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `operator_name` VARCHAR(64) DEFAULT NULL COMMENT '操作人姓名',
  `quote_no` VARCHAR(40) NOT NULL COMMENT '报价单号',
  `customer_name` VARCHAR(100) DEFAULT NULL COMMENT '顾客称呼/微信号',
  `price_tier` VARCHAR(24) NOT NULL DEFAULT 'RETAIL' COMMENT '报价口径：RETAIL(零售) | WHOLESALE(批发)',
  `items_json` JSON NOT NULL COMMENT '报价明细快照数组',
  `original_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '原价合计',
  `discount_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '优惠/抹零金额',
  `total_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '最终报价总额',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '报价备注',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_quotes_merchant_no` (`merchant_id`, `quote_no`),
  KEY `idx_quotes_merchant_created` (`merchant_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报价单历史记录表';

-- 注意：初始超级管理员（admin / admin123）与演示商户数据由后端启动时的 DataInitializer 自动幂等写入，
-- 避免在 SQL 中硬编码 BCrypt 哈希造成版本不一致问题。
