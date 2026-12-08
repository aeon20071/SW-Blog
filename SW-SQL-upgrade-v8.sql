/*
 * SW-Blog v3.4.0 P2 社区与运维升级脚本
 *
 * 目标（全部幂等，可重复执行）：
 *   1) 用户表 tb_sw_blog_user 增加 user_points（积分）、email_notify（邮件通知开关）。
 *   2) 通知表 tb_sw_blog_notification 增加 archived（归档）、email_sent（邮件已发标记）。
 *   3) 新增关注表 tb_sw_blog_follow（关注 / 粉丝，唯一键防重复）。
 *   4) 新增勋章体系：tb_sw_blog_badge（勋章定义） + tb_sw_blog_user_badge（用户获得）。
 *   5) 站点配置表 tb_sw_blog_site_config 增加 SMTP 邮件配置项（默认关闭，不填不发信）。
 *
 * 用法（对已有 sw_blog_db 执行，可重复运行）：
 *   mysql -uroot -p -h127.0.0.1 < SW-SQL-upgrade-v8.sql
 *
 * 前置：先执行 SW-SQL-upgrade-v7.sql；全新安装直接用 SW-SQL.sql（已内置新结构与新表）。
 */
SET NAMES utf8mb4;
USE `sw_blog_db`;

-- ---------------------------------------------------------------- 1) 用户表：积分与邮件开关
SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_user' AND `COLUMN_NAME`='user_points');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_sw_blog_user` ADD COLUMN `user_points` int(11) NOT NULL DEFAULT 0 COMMENT ''社区积分（发帖/评论/点赞/登录累计）'' AFTER `user_role`',
  'SELECT ''v8 user_points exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_user' AND `COLUMN_NAME`='email_notify');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_sw_blog_user` ADD COLUMN `email_notify` tinyint(1) NOT NULL DEFAULT 0 COMMENT ''站内通知是否同时发邮件 0否 1是'' AFTER `user_points`',
  'SELECT ''v8 email_notify exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- ---------------------------------------------------------------- 2) 通知表：归档与邮件标记
SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_notification' AND `COLUMN_NAME`='archived');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_sw_blog_notification` ADD COLUMN `archived` tinyint(1) NOT NULL DEFAULT 0 COMMENT ''归档标记 0正常 1已归档（不计未读）'' AFTER `read_status`',
  'SELECT ''v8 archived exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_notification' AND `COLUMN_NAME`='email_sent');
SET @s = IF(@c=0,
  'ALTER TABLE `tb_sw_blog_notification` ADD COLUMN `email_sent` tinyint(1) NOT NULL DEFAULT 0 COMMENT ''是否已邮件兜底 0否 1是'' AFTER `archived`',
  'SELECT ''v8 email_sent exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

SET @c = (SELECT COUNT(*) FROM `information_schema`.`STATISTICS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_notification' AND `INDEX_NAME`='idx_notice_archive');
SET @s = IF(@c=0,
  'CREATE INDEX `idx_notice_archive` ON `tb_sw_blog_notification` (`receiver_id`,`archived`,`create_time`)',
  'SELECT ''v8 idx_notice_archive exists'' AS info');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- ---------------------------------------------------------------- 3) 关注 / 粉丝
CREATE TABLE IF NOT EXISTS `tb_sw_blog_follow` (
  `follow_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `follower_id` bigint(20) NOT NULL COMMENT '关注人id',
  `following_id` bigint(20) NOT NULL COMMENT '被关注人id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  PRIMARY KEY (`follow_id`),
  UNIQUE KEY `uk_follow_pair` (`follower_id`,`following_id`),
  KEY `idx_following` (`following_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------- 4) 勋章体系
CREATE TABLE IF NOT EXISTS `tb_sw_blog_badge` (
  `badge_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '勋章主键',
  `badge_code` varchar(40) NOT NULL COMMENT '勋章编码（自动授予规则标识）',
  `badge_name` varchar(32) NOT NULL COMMENT '勋章名称',
  `badge_desc` varchar(128) NOT NULL DEFAULT '' COMMENT '勋章说明',
  `badge_icon` varchar(16) NOT NULL DEFAULT '★' COMMENT '展示图标（字符）',
  `badge_color` varchar(16) NOT NULL DEFAULT '#6038A1' COMMENT '主题色',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`badge_id`),
  UNIQUE KEY `uk_badge_code` (`badge_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `tb_sw_blog_user_badge` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `badge_id` int(11) NOT NULL COMMENT '勋章id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_badge` (`user_id`,`badge_id`),
  KEY `idx_user_badge_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 勋章定义（首次执行写入，已存在则不覆盖名称与文案）
INSERT INTO `tb_sw_blog_badge` (`badge_code`,`badge_name`,`badge_desc`,`badge_icon`,`badge_color`) VALUES
  ('first_post','初试锋芒','发布第一篇通过审核的文章','✎','#6038A1'),
  ('post_10','笔耕不辍','累计发布 10 篇文章','✦','#2F7FD1'),
  ('comment_10','热心互动','累计发表 10 条评论','✧','#00897B'),
  ('points_100','冉冉新星','社区积分达到 100','★','#E65100'),
  ('points_500','社区中坚','社区积分达到 500','✪','#C62828'),
  ('followers_10','人气伙伴','获得 10 位关注者','♥','#AD1457'),
  ('old_timer','元老成员','加入协会博客满 180 天','◆','#4527A0')
ON DUPLICATE KEY UPDATE `badge_desc`=VALUES(`badge_desc`);

-- ---------------------------------------------------------------- 5) SMTP 邮件配置（默认关闭）
INSERT INTO `tb_sw_blog_site_config` (`config_key`,`config_value`,`config_desc`) VALUES
  ('mail_enabled','0','站内通知是否同时发邮件 0否 1是（需配置下方 SMTP 参数）'),
  ('mail_host','','SMTP 服务器地址，如 smtp.qq.com'),
  ('mail_port','465','SMTP 端口，SSL 常用 465，STARTTLS 常用 587'),
  ('mail_username','','SMTP 登录账号'),
  ('mail_password','','SMTP 授权码（不在页面明文回显）'),
  ('mail_from','','发件人邮箱，留空则使用 mail_username'),
  ('mail_ssl','1','是否使用 SSL/TLS 1是 0否')
ON DUPLICATE KEY UPDATE `config_desc`=VALUES(`config_desc`);

-- ---------------------------------------------------------------- 迁移标记
CREATE TABLE IF NOT EXISTS `tb_sw_blog_schema_meta` (
  `meta_key` varchar(64) NOT NULL COMMENT '迁移标记键',
  `meta_value` varchar(64) NOT NULL DEFAULT '' COMMENT '标记值',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`meta_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tb_sw_blog_schema_meta` (`meta_key`,`meta_value`,`updated_time`)
  VALUES ('p2_v8_migrated','v3.4.0',NOW())
  ON DUPLICATE KEY UPDATE `meta_value`='v3.4.0',`updated_time`=NOW();

-- ---------------------------------------------------------------- 校验
SELECT `COLUMN_NAME`,`COLUMN_TYPE` FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_user'
    AND `COLUMN_NAME` IN ('user_points','email_notify');
SELECT `COLUMN_NAME`,`COLUMN_TYPE` FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA`='sw_blog_db' AND `TABLE_NAME`='tb_sw_blog_notification'
    AND `COLUMN_NAME` IN ('archived','email_sent');
SELECT TABLE_NAME FROM `information_schema`.`TABLES`
  WHERE `TABLE_SCHEMA`='sw_blog_db'
    AND `TABLE_NAME` IN ('tb_sw_blog_follow','tb_sw_blog_badge','tb_sw_blog_user_badge')
  ORDER BY TABLE_NAME;
SELECT `config_key`,`config_value` FROM `tb_sw_blog_site_config` WHERE `config_key` LIKE 'mail_%' ORDER BY `config_key`;
