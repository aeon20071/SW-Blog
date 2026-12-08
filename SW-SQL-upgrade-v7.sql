/*
 * SW-Blog v3.2.0 P1 现代博客标配能力升级脚本
 *
 * 目标（全部幂等，可重复执行）：
 *   1) 帖子表 tb_sw_blog_post 增加 summary / cover / slug / scheduled_time 字段，
 *      post_status 扩展 3=草稿 4=定时发布；正文搜索支持标题 + 摘要。
 *   2) 新增标签体系：tb_sw_blog_tag + tb_sw_blog_post_tag。
 *   3) 新增文章版本历史：tb_sw_blog_post_revision。
 *   4) 评论表 tb_post_comment 增加 status(0待审 1通过 2垃圾) 与 parent_comment_id（楼中楼多层）。
 *   5) 新增评论举报：tb_sw_blog_comment_report。
 *   6) 新增站点配置：tb_sw_blog_site_config（站名/页脚/备案号/关键词/描述/评论审核开关/敏感词）。
 *   7) 新增浏览记录：tb_sw_blog_post_view（按 visitor 去重，统计独立访客与来源）。
 *
 * 用法（对已有 sw_blog_db 执行，可重复运行）：
 *   mysql -uroot -p -h127.0.0.1 < SW-SQL-upgrade-v7.sql
 *
 * 前置：先执行 SW-SQL-upgrade-v6.sql；全新安装直接用 SW-SQL.sql（已内置新结构与新表）。
 */
SET NAMES utf8mb4;
USE `sw_blog_db`;

-- ---------------------------------------------------------------- 1) 帖子表扩展
SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post' AND `COLUMN_NAME`='post_summary');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_sw_blog_post` ADD COLUMN `post_summary` varchar(300) NOT NULL DEFAULT '''' COMMENT ''文章摘要/SEO描述'' AFTER `post_title`',
  'SELECT ''v7 post_summary exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post' AND `COLUMN_NAME`='post_cover');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_sw_blog_post` ADD COLUMN `post_cover` varchar(255) NOT NULL DEFAULT '''' COMMENT ''文章封面图URL'' AFTER `post_summary`',
  'SELECT ''v7 post_cover exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post' AND `COLUMN_NAME`='post_slug');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_sw_blog_post` ADD COLUMN `post_slug` varchar(120) NOT NULL DEFAULT '''' COMMENT ''SEO友好URL别名'' AFTER `post_cover`',
  'SELECT ''v7 post_slug exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post' AND `COLUMN_NAME`='scheduled_time');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_sw_blog_post` ADD COLUMN `scheduled_time` datetime DEFAULT NULL COMMENT ''定时发布时间，NULL表示不定时'' AFTER `post_status`',
  'SELECT ''v7 scheduled_time exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- 老数据回填 slug（用 post_id），避免空 slug
UPDATE `tb_sw_blog_post` SET `post_slug` = CONCAT('post-', `post_id`) WHERE `post_slug` IS NULL OR `post_slug`='';

-- ---------------------------------------------------------------- 2) 标签体系
CREATE TABLE IF NOT EXISTS `tb_sw_blog_tag` (
  `tag_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '标签主键',
  `tag_name` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标签名',
  `tag_slug` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '标签URL别名',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`tag_id`),
  UNIQUE KEY `uk_tag_name` (`tag_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `tb_sw_blog_post_tag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` bigint(20) NOT NULL COMMENT '帖子id',
  `tag_id` bigint(20) NOT NULL COMMENT '标签id',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_tag` (`post_id`,`tag_id`),
  KEY `idx_tag_post` (`tag_id`,`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tb_sw_blog_tag` (`tag_name`,`tag_slug`) VALUES
  ('Java','java'),('Spring Boot','spring-boot'),('前端','frontend'),('算法','algorithm'),
  ('数据库','database'),('Git','git'),('运维','devops'),('协会活动','event')
ON DUPLICATE KEY UPDATE `tag_slug`=VALUES(`tag_slug`);

-- ---------------------------------------------------------------- 3) 版本历史
CREATE TABLE IF NOT EXISTS `tb_sw_blog_post_revision` (
  `revision_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '版本主键',
  `post_id` bigint(20) NOT NULL COMMENT '帖子id',
  `version_no` int(11) NOT NULL DEFAULT 1 COMMENT '版本号',
  `post_title` varchar(64) NOT NULL DEFAULT '' COMMENT '该版本标题',
  `post_content` mediumtext NOT NULL COMMENT '该版本正文',
  `post_summary` varchar(300) NOT NULL DEFAULT '' COMMENT '该版本摘要',
  `edited_by` bigint(20) NOT NULL DEFAULT 0 COMMENT '编辑人id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '存档时间',
  PRIMARY KEY (`revision_id`),
  KEY `idx_revision_post` (`post_id`,`version_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- 4) 评论扩展
SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_post_comment' AND `COLUMN_NAME`='comment_status');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_post_comment` ADD COLUMN `comment_status` tinyint(4) NOT NULL DEFAULT 1 COMMENT ''0待审 1通过 2垃圾'' AFTER `is_deleted`',
  'SELECT ''v7 comment_status exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_post_comment' AND `COLUMN_NAME`='parent_comment_id');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_post_comment` ADD COLUMN `parent_comment_id` bigint(20) NOT NULL DEFAULT 0 COMMENT ''父评论id，支持楼中楼多层'' AFTER `parent_comment_user_id`',
  'SELECT ''v7 parent_comment_id exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_post_comment' AND `COLUMN_NAME`='edit_time');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_post_comment` ADD COLUMN `edit_time` datetime DEFAULT NULL COMMENT ''最后编辑时间'' AFTER `comment_status`',
  'SELECT ''v7 edit_time exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

UPDATE `tb_post_comment` SET `comment_status`=1 WHERE `comment_status` IS NULL OR `comment_status`=0;
UPDATE `tb_post_comment` SET `parent_comment_id`=0 WHERE `parent_comment_id` IS NULL;

-- ---------------------------------------------------------------- 5) 评论举报
CREATE TABLE IF NOT EXISTS `tb_sw_blog_comment_report` (
  `report_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '举报主键',
  `comment_id` bigint(20) NOT NULL COMMENT '被举报评论id',
  `reporter_id` bigint(20) NOT NULL COMMENT '举报人id',
  `reason` varchar(120) NOT NULL DEFAULT '' COMMENT '举报原因',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '0待处理 1已处理 2已忽略',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
  PRIMARY KEY (`report_id`),
  KEY `idx_report_status` (`status`,`create_time`),
  UNIQUE KEY `uk_report_once` (`comment_id`,`reporter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- 6) 站点配置
CREATE TABLE IF NOT EXISTS `tb_sw_blog_site_config` (
  `config_key` varchar(64) NOT NULL COMMENT '配置键',
  `config_value` varchar(1000) NOT NULL DEFAULT '' COMMENT '配置值',
  `config_desc` varchar(128) NOT NULL DEFAULT '' COMMENT '配置说明',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tb_sw_blog_site_config` (`config_key`,`config_value`,`config_desc`) VALUES
  ('site_name','SW-Blog','站点名称'),
  ('site_subtitle','软件协会官方博客','站点副标题'),
  ('site_description','信息学院软件协会官方博客，记录技术分享、活动回顾与协会成长','站点SEO描述'),
  ('site_keywords','软件协会,SW-Blog,Java,Spring Boot,技术分享,校园博客','站点SEO关键词'),
  ('footer_text','信息学院软件协会官方博客','页脚文案'),
  ('icp_no','','ICP备案号'),
  ('comment_audit','0','评论是否先审后发 0否 1是'),
  ('sensitive_words','广告,兼职,刷单,加群,博彩,赌博,代考,代写','敏感词，英文逗号分隔')
ON DUPLICATE KEY UPDATE `config_desc`=VALUES(`config_desc`);

-- ---------------------------------------------------------------- 7) 浏览记录（防刷 + 独立访客 + 来源）
CREATE TABLE IF NOT EXISTS `tb_sw_blog_post_view` (
  `view_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` bigint(20) NOT NULL COMMENT '帖子id',
  `visitor_key` varchar(64) NOT NULL DEFAULT '' COMMENT '访客标识（浏览器匿名cookie）',
  `user_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '登录用户id，游客为0',
  `referer` varchar(255) NOT NULL DEFAULT '' COMMENT '来源',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  PRIMARY KEY (`view_id`),
  KEY `idx_view_post` (`post_id`,`create_time`),
  KEY `idx_view_visitor` (`visitor_key`,`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- 迁移标记
CREATE TABLE IF NOT EXISTS `tb_sw_blog_schema_meta` (
  `meta_key` varchar(64) NOT NULL COMMENT '迁移标记键',
  `meta_value` varchar(64) NOT NULL DEFAULT '' COMMENT '标记值',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`meta_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tb_sw_blog_schema_meta` (`meta_key`,`meta_value`,`updated_time`)
  VALUES ('p1_v7_migrated','v3.2.0',NOW())
  ON DUPLICATE KEY UPDATE `meta_value`='v3.2.0',`updated_time`=NOW();

-- ---------------------------------------------------------------- 校验
SELECT `COLUMN_NAME`,`COLUMN_TYPE` FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_post'
    AND `COLUMN_NAME` IN ('post_summary','post_cover','post_slug','scheduled_time');
SELECT TABLE_NAME FROM `information_schema`.`TABLES`
  WHERE `TABLE_SCHEMA`='sw_blog_db'
    AND `TABLE_NAME` IN ('tb_sw_blog_tag','tb_sw_blog_post_tag','tb_sw_blog_post_revision',
                         'tb_sw_blog_comment_report','tb_sw_blog_site_config','tb_sw_blog_post_view')
  ORDER BY TABLE_NAME;
SELECT `config_key`,`config_value` FROM `tb_sw_blog_site_config` ORDER BY `config_key`;
