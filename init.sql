
CREATE TABLE IF NOT EXISTS `t_currency` (
  `f_id` int unsigned NOT NULL,
  `f_name` varchar(8) NOT NULL,
  `f_full_name` varchar(32) NOT NULL DEFAULT '',
  `f_logo` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`f_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


CREATE TABLE IF NOT EXISTS `t_symbol` (
  `f_id` int unsigned NOT NULL,
  `f_base` int unsigned NOT NULL,
  `f_base_name` varchar(8) NOT NULL,
  `f_quote` int unsigned NOT NULL,
  `f_quote_name` varchar(8) NOT NULL,
  `f_base_scale` int unsigned NOT NULL,
  `f_quote_scale` int unsigned NOT NULL,
  `f_taker_fee` decimal(5,4) NOT NULL,
  `f_maker_fee` decimal(5,4) NOT NULL,
  `f_min_amount` decimal(20,8) NOT NULL,
  `f_min_vol` decimal(20,8) NOT NULL,
  `f_openning` tinyint(1) unsigned NOT NULL DEFAULT '0',
  `f_enable_market_order` tinyint(1) unsigned NOT NULL,
  PRIMARY KEY (`f_id`),
  UNIQUE KEY `uni_base_quote` (`f_base`,`f_quote`),
  KEY `idx_base` (`f_base`),
  KEY `idx_base_quote` (`f_base`,`f_quote`),
  KEY `idx_quote` (`f_quote`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `t_sequence` (
  `f_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `f_cmd` text NOT NULL,
  `f_status` int unsigned NOT NULL DEFAULT '0' COMMENT '0:pending,1:accept,2:reject',
  `f_timestamp` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`f_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `t_clearing_result` (
  `f_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `f_event_id` bigint unsigned NOT NULL,
  `f_order_id` bigint unsigned NOT NULL,
  `f_user_id` varchar(66) NOT NULL,
  `f_status` int unsigned NOT NULL,
  `f_role` int unsigned NOT NULL,
  `f_ask_or_bid` int unsigned NOT NULL,
  `f_price` decimal(20,8) NOT NULL,
  `f_quote_delta` decimal(20,8) NOT NULL,
  `f_base_delta` decimal(20,8) NOT NULL,
  `f_quote_available` decimal(20,8) NOT NULL,
  `f_base_available` decimal(20,8) NOT NULL,
  `f_quote_frozen` decimal(20,8) NOT NULL,
  `f_base_frozen` decimal(20,8) NOT NULL,
  `f_quote_charge` decimal(20,8) NOT NULL,
  `f_base_charge` decimal(20,8) NOT NULL,
  `f_timestamp` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`f_id`),
  UNIQUE KEY `f_event_id` (`f_event_id`,`f_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `t_stick` (
  `f_id` bigint NOT NULL,
  `f_open` varchar(20) NOT NULL,
  `f_close` varchar(20) NOT NULL,
  `f_high` varchar(20) NOT NULL,
  `f_low` varchar(20) NOT NULL,
  `f_amount` varchar(32) NOT NULL,
  `f_vol` varchar(36) NOT NULL,
  `f_last_cr` bigint NOT NULL,
  PRIMARY KEY (`f_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `t_order` (
  `f_id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `f_version` bigint unsigned NOT NULL default 0,
  `f_user_id` varchar(66) NOT NULL COMMENT '用户编号',
  `f_amount` decimal(20,8) NOT NULL COMMENT '数量',
  `f_price` decimal(20,8) NOT NULL COMMENT '价格',
  `f_order_type` int unsigned NOT NULL COMMENT '订单类型',
  `f_timestamp` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '挂单时间',
  `f_status` int NOT NULL DEFAULT '0' COMMENT '状态',
  `f_base_fee` decimal(5,4) NOT NULL DEFAULT '0.0000' COMMENT '基础币手续费',
  `f_quote_fee` decimal(5,4) NOT NULL DEFAULT '0.0000' COMMENT '计价币手续费',
  `f_last_cr` bigint NOT NULL DEFAULT 0,
  `f_matched_quote_amount` decimal(20,8) NOT NULL DEFAULT '0.00000000' COMMENT '已成交计价币数量',
  `f_matched_base_amount` decimal(20,8) NOT NULL DEFAULT '0.00000000' COMMENT '已成交基础币数量',
  PRIMARY KEY (`f_id`),
  KEY `idx_user_id` (`f_user_id`),
  KEY `idx_user_id_and_status` (`f_user_id`, `f_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;