-- ============================================================
-- SW-Blog v3.7.0 P1 补齐升级脚本
--   1) 站点数据分析：复用 tb_sw_blog_post_view，新增聚合查询所需索引
--   2) 媒体库：tb_sw_blog_media（上传文件登记 / 复用 / 删除 / 容量统计）
--   3) 读者邮件订阅：tb_sw_blog_subscriber（订阅 / 确认 / 一键退订）
--   4) Markdown 写作：文章表新增 post_format 标记（0 富文本 / 1 Markdown）
--   5) 评论增强：评论表新增 mention / fold 相关字段
-- 目标库：sw_blog_db
-- 特性：可重复执行（幂等），不删除任何既有数据
-- ============================================================

USE `sw_blog_db`;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------- 1) 媒体库
CREATE TABLE IF NOT EXISTS `tb_sw_blog_media` (
  `media_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '媒体主键',
  `file_name` varchar(191) NOT NULL COMMENT '磁盘文件名（相对 upload 目录）',
  `original_name` varchar(255) NOT NULL DEFAULT '' COMMENT '原始文件名',
  `file_url` varchar(500) NOT NULL DEFAULT '' COMMENT '公开访问 URL',
  `mime_type` varchar(100) NOT NULL DEFAULT '' COMMENT 'MIME 类型',
  `file_size` bigint(20) NOT NULL DEFAULT 0 COMMENT '字节数',
  `uploader_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '上传者id，0 为系统',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`media_id`),
  UNIQUE KEY `uk_media_file` (`file_name`),
  KEY `idx_media_uploader` (`uploader_id`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- 2) 邮件订阅
CREATE TABLE IF NOT EXISTS `tb_sw_blog_subscriber` (
  `subscriber_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订阅主键',
  `email` varchar(191) NOT NULL COMMENT '订阅邮箱',
  `token` varchar(64) NOT NULL COMMENT '确认/退订令牌',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '0待确认 1已订阅 2已退订',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '订阅时间',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
  PRIMARY KEY (`subscriber_id`),
  UNIQUE KEY `uk_subscriber_email` (`email`),
  UNIQUE KEY `uk_subscriber_token` (`token`),
  KEY `idx_subscriber_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- 3) 文章表新增格式标记（幂等 ALTER）
SET @col_post_format = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post' AND `COLUMN_NAME`='post_format');
SET @sql_post_format = IF(@col_post_format = 0,
  'ALTER TABLE `tb_sw_blog_post` ADD COLUMN `post_format` tinyint(4) NOT NULL DEFAULT 0 COMMENT ''0富文本 1Markdown'' AFTER `post_content`',
  'SELECT 1');
PREPARE stmt_post_format FROM @sql_post_format;
EXECUTE stmt_post_format;
DEALLOCATE PREPARE stmt_post_format;

-- Markdown 原文（编辑时回填源码，避免 HTML→MD 反解失真）
SET @col_post_source = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post' AND `COLUMN_NAME`='post_source');
SET @sql_post_source = IF(@col_post_source = 0,
  'ALTER TABLE `tb_sw_blog_post` ADD COLUMN `post_source` mediumtext COMMENT ''Markdown 原文（post_format=1 时有值）'' AFTER `post_format`',
  'SELECT 1');
PREPARE stmt_post_source FROM @sql_post_source;
EXECUTE stmt_post_source;
DEALLOCATE PREPARE stmt_post_source;

-- ---------------------------------------------------------------- 4) 评论表新增 @提及与折叠标记（幂等 ALTER）
SET @col_mention = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_post_comment' AND `COLUMN_NAME`='mention_user_ids');
SET @sql_mention = IF(@col_mention = 0,
  'ALTER TABLE `tb_post_comment` ADD COLUMN `mention_user_ids` varchar(255) NOT NULL DEFAULT '''' COMMENT ''@提及用户id，逗号分隔'' AFTER `comment_body`',
  'SELECT 1');
PREPARE stmt_mention FROM @sql_mention;
EXECUTE stmt_mention;
DEALLOCATE PREPARE stmt_mention;

SET @col_folded = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_post_comment' AND `COLUMN_NAME`='folded');
SET @sql_folded = IF(@col_folded = 0,
  'ALTER TABLE `tb_post_comment` ADD COLUMN `folded` tinyint(1) NOT NULL DEFAULT 0 COMMENT ''0正常 1折叠（低赞/长评）'' AFTER `comment_status`',
  'SELECT 1');
PREPARE stmt_folded FROM @sql_folded;
EXECUTE stmt_folded;
DEALLOCATE PREPARE stmt_folded;

-- ---------------------------------------------------------------- 5) 浏览记录来源索引（数据分析按时间聚合）
SET @idx_view_time = (SELECT COUNT(*) FROM `information_schema`.`STATISTICS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post_view' AND `INDEX_NAME`='idx_view_time');
SET @sql_view_time = IF(@idx_view_time = 0,
  'CREATE INDEX `idx_view_time` ON `tb_sw_blog_post_view` (`create_time`)',
  'SELECT 1');
PREPARE stmt_view_time FROM @sql_view_time;
EXECUTE stmt_view_time;
DEALLOCATE PREPARE stmt_view_time;

-- ---------------------------------------------------------------- 6) 站点配置
INSERT INTO `tb_sw_blog_site_config` (`config_key`,`config_value`,`config_desc`) VALUES
  ('subscription_enabled','0','读者邮件订阅开关 0关闭 1开启（需同时配置 SMTP 邮件）'),
  ('comment_fold_threshold','0','评论点赞数低于该值自动折叠（默认0不折叠）'),
  ('analytics_enabled','1','站点数据分析开关 0关闭 1开启')
ON DUPLICATE KEY UPDATE `config_desc`=VALUES(`config_desc`);

-- ---------------------------------------------------------------- 7) 迁移标记
INSERT INTO `tb_sw_blog_schema_meta` (`meta_key`,`meta_value`,`updated_time`)
  VALUES ('p3_v10_migrated','v3.7.0',NOW())
  ON DUPLICATE KEY UPDATE `meta_value`='v3.7.0',`updated_time`=NOW();

-- ---------------------------------------------------------------- 8) 校验
SELECT TABLE_NAME FROM `information_schema`.`TABLES`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME` IN ('tb_sw_blog_media','tb_sw_blog_subscriber');
SELECT `COLUMN_NAME`,`COLUMN_TYPE` FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post' AND `COLUMN_NAME`='post_format';
SELECT `config_key`,`config_value` FROM `tb_sw_blog_site_config`
  WHERE `config_key` IN ('subscription_enabled','comment_fold_threshold','analytics_enabled');
