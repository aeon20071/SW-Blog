-- ============================================================
-- SW-Blog v3.5.0 自动审核（P0 内容治理）数据库升级脚本
-- 目标库：sw_blog_db
-- 特性：可重复执行（幂等），不删除任何既有数据
-- ============================================================

USE `sw_blog_db`;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------- 1) 自动审核决策日志
CREATE TABLE IF NOT EXISTS `tb_sw_blog_moderation_log` (
  `log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '审核日志主键',
  `target_type` varchar(16) NOT NULL COMMENT '对象类型 post/comment',
  `target_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '对象id；拒绝且未入库时为0',
  `author_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '作者id',
  `decision` tinyint(4) NOT NULL DEFAULT 0 COMMENT '0自动通过 1转人工 2自动拒绝',
  `score` int(11) NOT NULL DEFAULT 0 COMMENT '风险分0-100，越高越危险',
  `reasons` varchar(500) NOT NULL DEFAULT '' COMMENT '命中规则说明，分号分隔',
  `sample` varchar(300) NOT NULL DEFAULT '' COMMENT '被审核内容摘要，便于追溯',
  `rule_version` varchar(16) NOT NULL DEFAULT 'v3.5.0' COMMENT '规则版本',
  `cost_ms` int(11) NOT NULL DEFAULT 0 COMMENT '审核耗时毫秒',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '审核时间',
  PRIMARY KEY (`log_id`),
  KEY `idx_mod_target` (`target_type`,`target_id`),
  KEY `idx_mod_time` (`create_time`),
  KEY `idx_mod_decision` (`decision`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- 2) 自动审核配置
INSERT INTO `tb_sw_blog_site_config` (`config_key`,`config_value`,`config_desc`) VALUES
  ('auto_mod_enabled','1','自动审核总开关 0关闭 1开启'),
  ('auto_mod_post_enabled','1','文章自动审核开关 0关闭 1开启'),
  ('auto_mod_comment_enabled','1','评论自动审核开关 0关闭 1开启'),
  ('auto_mod_block_words','博彩,赌博,代考,代写,刷单,办证,发票,裸聊,违禁品','硬拒绝词，命中即拒绝，英文逗号分隔'),
  ('auto_mod_reject_score','80','风险分达到该值自动拒绝'),
  ('auto_mod_pending_score','40','风险分达到该值转人工审核'),
  ('auto_mod_min_post_length','30','文章正文少于该字符数增加风险分'),
  ('auto_mod_min_comment_length','4','评论正文少于该字符数增加风险分'),
  ('auto_mod_max_links','3','正文允许的最大链接数，超出增加风险分'),
  ('auto_mod_trust_role','2','角色等级达到该值直接通过 0会员 1作者 2编辑 3管理员 4站长'),
  ('auto_mod_trust_points','60','积分达到该值降低风险分'),
  ('auto_mod_trust_days','7','注册满该天数降低风险分'),
  ('auto_mod_reject_history','2','历史被拒次数达到该值强制转人工')
ON DUPLICATE KEY UPDATE `config_desc`=VALUES(`config_desc`);

-- ---------------------------------------------------------------- 3) 迁移标记
CREATE TABLE IF NOT EXISTS `tb_sw_blog_schema_meta` (
  `meta_key` varchar(64) NOT NULL COMMENT '迁移标记键',
  `meta_value` varchar(64) NOT NULL DEFAULT '' COMMENT '标记值',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`meta_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tb_sw_blog_schema_meta` (`meta_key`,`meta_value`,`updated_time`)
  VALUES ('p3_v9_migrated','v3.5.0',NOW())
  ON DUPLICATE KEY UPDATE `meta_value`='v3.5.0',`updated_time`=NOW();

-- ---------------------------------------------------------------- 4) 校验
SELECT TABLE_NAME FROM `information_schema`.`TABLES`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_moderation_log';
SELECT `config_key`,`config_value` FROM `tb_sw_blog_site_config`
  WHERE `config_key` LIKE 'auto_mod_%' ORDER BY `config_key`;
