-- Flyway V1 baseline: 全新数据库执行当前完整 schema 与演示数据。
-- 已有数据库由 baseline-version=10 接管，本脚本会被跳过；历史逐版本升级脚本已移除。
/*
 SW-Blog 初始化脚本 · 信息学院软件协会官方博客
 数据按「大学软件协会」定位重制：协会公告 / 技术分享 / 活动回顾 / 学习资源 / 问答讨论 / 项目展示 / 招新纳新
 时间统一用 DATE_SUB(NOW(), INTERVAL n HOUR) 生成，保证任意时间导入后「本周热议」「周榜」都有内容。
 账号密码（v3.1.0 安全修复）：前后台共用 tb_sw_blog_user，密码统一 123456（首次登录自动升级为 PBKDF2 加盐摘要）；
 角色 0=会员 1=认证作者 2=编辑 3=管理员 4=站长（未登录游客为第六级访问层）。
 swa 为站长，president 为管理员，teacher 为编辑，zhou 为认证作者，其余为会员。
 v3.2.0 P1 标配能力：帖子新增摘要/封面/slug/定时发布，post_status 扩展 3=草稿 4=定时；
 新增标签、版本历史、评论举报、站点配置、浏览记录等表。
*/
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
-- 库连接由 Spring 数据源指定，Flyway 迁移中禁止 USE/CREATE DATABASE，避免写错库。

DROP TABLE IF EXISTS `tb_sw_blog_post`;
CREATE TABLE `tb_sw_blog_post` (
  `post_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '帖子主键id',
  `publish_user_id` bigint(20) NOT NULL COMMENT '发布者id',
  `post_title` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '帖子标题',
  `post_summary` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '文章摘要/SEO描述',
  `post_cover` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '文章封面图URL',
  `post_slug` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'SEO友好URL别名',
  `post_content` mediumtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '帖子内容',
  `post_format` tinyint(4) NOT NULL DEFAULT 0 COMMENT '0富文本 1Markdown',
  `post_source` mediumtext COMMENT 'Markdown 原文（post_format=1 时有值）',
  `post_category_id` int(11) NOT NULL COMMENT '帖子分类id',
  `post_category_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '帖子分类(冗余字段)',
  `post_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0-待审 1-通过 2-驳回 3-草稿 4-定时发布',
  `scheduled_time` datetime DEFAULT NULL COMMENT '定时发布时间，NULL表示不定时',
  `post_views` bigint(20) NOT NULL DEFAULT '0' COMMENT '阅读量',
  `post_comments` bigint(20) NOT NULL DEFAULT '0' COMMENT '评论量',
  `post_collects` bigint(20) NOT NULL DEFAULT '0' COMMENT '收藏量',
  `last_update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最新修改时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  PRIMARY KEY (`post_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

DROP TABLE IF EXISTS `tb_sw_blog_title`;
CREATE TABLE `tb_sw_blog_title` (
  `tid` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(50) DEFAULT NULL,
  `turl` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`tid`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `tb_sw_blog_user`;
CREATE TABLE `tb_sw_blog_user` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户主键id',
  `login_name` varchar(32) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '登陆名称(默认为邮箱号码)',
  `password_md5` varchar(128) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '密码摘要：旧32位MD5兼容，新PBKDF2带随机盐',
  `nick_name` varchar(8) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '昵称',
  `head_img_url` varchar(128) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '头像',
  `gender` varchar(4) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '性别',
  `location` varchar(4) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '居住地',
  `introduce` varchar(32) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '个人简介',
  `user_status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '用户状态 0=正常 1=禁言 2=封禁',
  `user_role` tinyint(1) NOT NULL DEFAULT '0' COMMENT '账号角色 0=会员 1=认证作者 2=编辑 3=管理员 4=站长',
  `user_points` int(11) NOT NULL DEFAULT 0 COMMENT '社区积分（发帖/评论/点赞/登录累计）',
  `email_notify` tinyint(1) NOT NULL DEFAULT 0 COMMENT '站内通知是否同时发邮件 0否 1是',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '软删除标记 0=正常 1=已删除（保留关联数据）',
  `last_login_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最新登录时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

DROP TABLE IF EXISTS `tb_post_category`;
CREATE TABLE `tb_post_category` (
  `category_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '分类表主键',
  `category_name` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类的名称',
  `category_rank` int(11) NOT NULL DEFAULT '1' COMMENT '分类的排序值 被使用的越多数值越大',
  `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否删除 0=否 1=是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

DROP TABLE IF EXISTS `tb_post_collect_record`;
CREATE TABLE `tb_post_collect_record` (
  `record_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `post_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '收藏帖子主键',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '收藏者id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`record_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

DROP TABLE IF EXISTS `tb_post_comment`;
CREATE TABLE `tb_post_comment` (
  `comment_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `post_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联的帖子主键',
  `comment_user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '评论者id',
  `comment_body` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '评论内容',
  `mention_user_ids` varchar(255) NOT NULL DEFAULT '' COMMENT '@提及用户id，逗号分隔',
  `parent_comment_user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '所回复的上一级评论的userId',
  `parent_comment_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '父评论id，支持楼中楼多层',
  `comment_create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  `is_deleted` tinyint(4) DEFAULT '0' COMMENT '是否删除 0-未删除 1-已删除',
  `comment_status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '0待审 1通过 2垃圾',
  `folded` tinyint(1) NOT NULL DEFAULT 0 COMMENT '0正常 1折叠',
  `edit_time` datetime DEFAULT NULL COMMENT '最后编辑时间',
  PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

/* ---------- v2.0.0 互动记录：帖子点赞 / 分享、评论点赞共用一张表 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_reaction`;
CREATE TABLE `tb_sw_blog_reaction` (
  `record_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `target_type` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'post_like / post_share / comment_like',
  `target_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '帖子或评论id',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '操作用户id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `uk_reaction` (`target_type`,`target_id`,`user_id`),
  KEY `idx_reaction_target` (`target_type`,`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

/* ---------- v3.7.0 P1 媒体库 / 邮件订阅 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_media`;
CREATE TABLE `tb_sw_blog_media` (
  `media_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '媒体主键',
  `file_name` varchar(191) NOT NULL COMMENT '磁盘文件名',
  `original_name` varchar(255) NOT NULL DEFAULT '' COMMENT '原始文件名',
  `file_url` varchar(500) NOT NULL DEFAULT '' COMMENT '公开访问 URL',
  `mime_type` varchar(100) NOT NULL DEFAULT '' COMMENT 'MIME 类型',
  `file_size` bigint(20) NOT NULL DEFAULT 0 COMMENT '字节数',
  `uploader_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '上传者id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`media_id`),
  UNIQUE KEY `uk_media_file` (`file_name`),
  KEY `idx_media_uploader` (`uploader_id`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS `tb_sw_blog_subscriber`;
CREATE TABLE `tb_sw_blog_subscriber` (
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

/* ---------- v2.8.0 站内通知：审核通过 / 帖子被评论 / 评论被回复 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_notification`;
CREATE TABLE `tb_sw_blog_notification` (
  `notification_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `receiver_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '接收人id',
  `sender_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '触发人id，0 为系统',
  `type` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'post_approved / post_reply / comment_reply',
  `post_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联帖子id',
  `comment_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联评论id',
  `content` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '通知文案',
  `read_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0-未读 1-已读',
  `archived` tinyint(1) NOT NULL DEFAULT 0 COMMENT '归档标记 0正常 1已归档（不计未读）',
  `email_sent` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已邮件兜底 0否 1是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '通知时间',
  PRIMARY KEY (`notification_id`),
  KEY `idx_notice_receiver` (`receiver_id`,`read_status`),
  KEY `idx_notice_archive` (`receiver_id`,`archived`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

/* ---------- v3.0.0 操作审计：审核 / 会员管理 / 角色变更留痕 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_audit_log`;
CREATE TABLE `tb_sw_blog_audit_log` (
  `log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '审计主键',
  `operator_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '操作人id，0 为系统',
  `operator_name` varchar(32) NOT NULL DEFAULT '' COMMENT '操作人昵称快照',
  `action` varchar(64) NOT NULL DEFAULT '' COMMENT '动作：post_approve / user_status / role_change 等',
  `target_type` varchar(32) NOT NULL DEFAULT '' COMMENT '对象类型：post / user / title',
  `target_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '对象id',
  `detail` varchar(255) NOT NULL DEFAULT '' COMMENT '操作详情',
  `ip` varchar(64) NOT NULL DEFAULT '' COMMENT '操作来源 IP',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`log_id`),
  KEY `idx_audit_time` (`create_time`),
  KEY `idx_audit_operator` (`operator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/* ---------- v3.2.0 标签体系 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_tag`;
CREATE TABLE `tb_sw_blog_tag` (
  `tag_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '标签主键',
  `tag_name` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标签名',
  `tag_slug` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '标签URL别名',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`tag_id`),
  UNIQUE KEY `uk_tag_name` (`tag_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS `tb_sw_blog_post_tag`;
CREATE TABLE `tb_sw_blog_post_tag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` bigint(20) NOT NULL COMMENT '帖子id',
  `tag_id` bigint(20) NOT NULL COMMENT '标签id',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_tag` (`post_id`,`tag_id`),
  KEY `idx_tag_post` (`tag_id`,`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/* ---------- v3.2.0 文章版本历史 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_post_revision`;
CREATE TABLE `tb_sw_blog_post_revision` (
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

/* ---------- v3.2.0 评论举报 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_comment_report`;
CREATE TABLE `tb_sw_blog_comment_report` (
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

/* ---------- v3.2.0 站点配置 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_site_config`;
CREATE TABLE `tb_sw_blog_site_config` (
  `config_key` varchar(64) NOT NULL COMMENT '配置键',
  `config_value` varchar(1000) NOT NULL DEFAULT '' COMMENT '配置值',
  `config_desc` varchar(128) NOT NULL DEFAULT '' COMMENT '配置说明',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/* ---------- v3.2.0 浏览记录（防刷 + 独立访客 + 来源） ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_post_view`;
CREATE TABLE `tb_sw_blog_post_view` (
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

/* ---------- v3.4.0 P2 关注 / 粉丝 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_follow`;
CREATE TABLE `tb_sw_blog_follow` (
  `follow_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `follower_id` bigint(20) NOT NULL COMMENT '关注人id',
  `following_id` bigint(20) NOT NULL COMMENT '被关注人id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  PRIMARY KEY (`follow_id`),
  UNIQUE KEY `uk_follow_pair` (`follower_id`,`following_id`),
  KEY `idx_following` (`following_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/* ---------- v3.4.0 P2 勋章体系 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_badge`;
CREATE TABLE `tb_sw_blog_badge` (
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

DROP TABLE IF EXISTS `tb_sw_blog_user_badge`;
CREATE TABLE `tb_sw_blog_user_badge` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `badge_id` int(11) NOT NULL COMMENT '勋章id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_badge` (`user_id`,`badge_id`),
  KEY `idx_user_badge_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/* ---------- v3.5.0 自动审核决策日志 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_moderation_log`;
CREATE TABLE `tb_sw_blog_moderation_log` (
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

/* ---------- v3.4.0 迁移标记 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_schema_meta`;
CREATE TABLE `tb_sw_blog_schema_meta` (
  `meta_key` varchar(64) NOT NULL COMMENT '迁移标记键',
  `meta_value` varchar(64) NOT NULL DEFAULT '' COMMENT '标记值',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`meta_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;

/* ---------- 分类 ---------- */
INSERT INTO `tb_post_category` (`category_id`,`category_name`,`category_rank`,`is_deleted`,`create_time`) VALUES
(1,'协会公告',12,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(2,'技术分享',11,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(3,'活动回顾',10,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(4,'学习资源',9,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(5,'问答讨论',8,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(6,'项目展示',7,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(7,'招新纳新',6,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(8,'其它',1,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR));

/* ---------- 会员 ---------- */
INSERT INTO `tb_sw_blog_user` (`user_id`,`login_name`,`password_md5`,`nick_name`,`head_img_url`,`gender`,`location`,`introduce`,`user_status`,`last_login_time`,`create_time`) VALUES
(1,'swa@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','软件协会','/images/avatar/default.png','未知','信院','信息学院软件协会官方账号',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(2,'teacher@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','指导老师-陈慕远','/images/avatar/1.jpg','男','信院','协会指导老师·软件工程',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(3,'president@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','主席-刘洆洆','/images/avatar/12.jpg','男','信院','软件协会主席·后端方向',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(4,'zhou@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','技术部-周亦桁','/images/avatar/3.jpeg','男','信院','技术部部长·Java/Spring',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(5,'ning@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','设计部-宁晚柠','/images/avatar/2.jpg','女','信院','设计部·视觉与插画',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(6,'chen@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','算法部-陈屿宸','/images/avatar/5.jpg','男','信院','算法部·ACM 集训队',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(7,'man@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','技术部-满知夏','/images/avatar/00.jpg','女','信院','2025级计科·Web 前端',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(8,'lu@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','新生-陆知遥','/images/avatar/4.png','未知','信院','2026级新生·请多指教',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(9,'backend@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','技术部-袁景行','/images/avatar/16.jpeg','男','信院','大三·后端方向',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(10,'tuantuan@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','活动部-团子','/images/avatar/6.png','未知','信院','大二·活动运营',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(11,'zhou2@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','算法部-周砚舟','/images/avatar/18.jpg','男','信院','研一·图论方向',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(12,'ke@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','测试组-柯然','/images/avatar/7.jpg','未知','信院','大二·质量保障',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(13,'kai@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','运维组-凯文','/images/avatar/10.jpg','未知','信院','大三·部署与 Linux',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(14,'you@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','设计部-尤柚','/images/avatar/8.jpg','女','信院','大三·UI 与交互',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(15,'yue@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','技术部-岳朗','/images/avatar/25.jpg','男','信院','2026级·计算机',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(16,'he@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','设计部-何清禾','/images/avatar/13.jpg','女','信院','2026级·软工',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(17,'lin@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','大数据组-林叙白','/images/avatar/26.jpg','男','信院','大四·数据分析',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(18,'mo@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','移动端-莫寒','/images/avatar/15.jpeg','未知','信院','大二·移动端',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(19,'cheng@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','产品部-程澄','/images/avatar/14.jpg','未知','信院','大三·产品与文档',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(20,'juzi@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','考研组-橘子','/images/avatar/11.jpg','未知','信院','大四·备考中',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(21,'lin2@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','设计部-林申燊','/images/avatar/17.jpg','女','信院','设计部·视觉设计',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(22,'shen@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','技术部-沈砚','/images/avatar/28.jpg','女','信院','大三·全栈方向',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(23,'xu@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','新媒体-徐念','/images/avatar/19.jpg','女','信院','大二·推送与运营',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(24,'gu@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','设计部-顾晚','/images/avatar/20.jpg','女','信院','大一·海报与排版',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(25,'tang@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','技术部-唐棠','/images/avatar/21.jpg','女','信院','大三·数据可视化',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(26,'jiang@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','算法部-江迟','/images/avatar/22.jpg','女','信院','研一·机器学习',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(27,'wu@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','技术部-吴桐','/images/avatar/24.png','未知','信院','大二·后端开发',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)),
(28,'zhao@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','活动部-赵岚','/images/avatar/27.jpg','未知','信院','大一·活动组织',0,DATE_SUB(NOW(), INTERVAL 300 HOUR),DATE_SUB(NOW(), INTERVAL 300 HOUR)));

/* ---------- v3.0.0 角色授权：站长 / 管理员 / 编辑 / 认证作者 ---------- */
UPDATE `tb_sw_blog_user` SET `user_role`=4 WHERE `login_name`='swa@swa.edu.cn';
UPDATE `tb_sw_blog_user` SET `user_role`=3 WHERE `login_name`='president@swa.edu.cn';
UPDATE `tb_sw_blog_user` SET `user_role`=2 WHERE `login_name`='teacher@swa.edu.cn';
UPDATE `tb_sw_blog_user` SET `user_role`=1 WHERE `login_name`='zhou@swa.edu.cn';

/* ---------- 协会公告（首页右栏） ---------- */
INSERT INTO `tb_sw_blog_title` (`tid`,`title`,`turl`) VALUES
(1,'SW-Blog 官方博客上线公告','/detail/19'),
(2,'2026 秋季招新补录通知','/detail/1'),
(3,'第 12 届程序设计竞赛报名开启','/detail/2'),
(4,'技术沙龙：从 0 到 1 搭一个 Spring Boot 博客','/detail/3'),
(5,'协会实验室机房开放时间安排','/detail/4'),
(6,'关于组织参加 2027 年蓝桥杯的通知','/detail/5');

/* ---------- 帖子 ---------- */
INSERT INTO `tb_sw_blog_post` (`post_id`,`publish_user_id`,`post_title`,`post_content`,`post_category_id`,`post_category_name`,`post_status`,`post_views`,`post_comments`,`post_collects`,`last_update_time`,`create_time`) VALUES
(1,1,'2026 秋季软件协会招新补录通知','<p>各位同学：信息学院软件协会 2026 秋季招新补录正式启动，欢迎所有对软件开发感兴趣的同学加入。本次补录面向全校 2025、2026 级本科生，不限专业，零基础也可以报名。</p><h3>招新部门</h3><ul><li>技术部：Java / Web 前后端 / 移动开发</li><li>算法部：程序设计竞赛、刷题与集训</li><li>活动部：技术沙龙、讲座策划与宣传运营</li></ul><h3>报名方式与时间</h3><p>填写协会公众号报名表，并把一份简历或一段自我介绍发送至 <strong>swa@swa.edu.cn</strong>，邮件标题统一为「补录-姓名-学号」。报名截止 12 月 8 日 22:00，面试安排在 12 月中旬，具体场次将在协会公告栏同步发布。</p><blockquote>协会每周有固定技术沙龙与项目实践，新成员会配一名学长学姐带做第一个小项目，不用担心跟不上。</blockquote>',1,'协会公告',1,862,5,4,DATE_SUB(NOW(), INTERVAL 26 HOUR),DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(2,1,'第 12 届「程序设计竞赛」报名开启','<p>由信息学院软件协会承办的第 12 届程序设计竞赛开始报名啦！本届延续个人赛形式，题目覆盖基础算法、数据结构、动态规划与简单图论，适合有一定 C/C++ 或 Java 基础的同学练手。</p><h3>赛程安排</h3><ul><li>报名：即日起至 12 月 12 日</li><li>热身赛：12 月 14 日 晚 19:00（线上）</li><li>正式赛：12 月 20 日 下午 14:00，信息学院实验室 302</li></ul><p>报名请在本站「问答讨论」区留言或联系算法组负责人。赛后我们会发布完整题解，并择优推荐进入校集训队。</p><blockquote>往届赛题与题解已整理在「学习资源」板块，建议先做一遍热身赛再决定组队。</blockquote>',1,'协会公告',1,734,4,4,DATE_SUB(NOW(), INTERVAL 48 HOUR),DATE_SUB(NOW(), INTERVAL 48 HOUR)),
(3,1,'技术沙龙预告：从 0 到 1 搭一个 Spring Boot 博客','<p>本周五晚的技术沙龙由技术部主讲，带大家用两个小时把一个博客系统从空目录跑到能发帖子。内容包括 Maven 依赖、Spring Boot 项目结构、Thymeleaf 模板渲染，以及 MySQL 建表与增删改查。</p><h3>活动信息</h3><ul><li>时间：周五 19:00 - 21:00</li><li>地点：信息学院楼 A305</li><li>自带笔记本，提前装好 JDK 17 与 IDEA</li></ul><p>现场会提供完整代码仓库与初始化 SQL，跟着敲就能跑通。没有 Java 基础的同学也欢迎旁听，我们会先花 20 分钟讲清 Web 请求是怎么走到数据库的。</p>',1,'协会公告',1,615,4,3,DATE_SUB(NOW(), INTERVAL 62 HOUR),DATE_SUB(NOW(), INTERVAL 62 HOUR)),
(4,1,'协会实验室机房开放时间与预约规则','<p>为方便大家做项目和备赛，协会实验室机房本学期继续面向会员开放。</p><h3>开放时间</h3><ul><li>周一至周五：18:00 - 22:00</li><li>周末：09:00 - 21:00</li><li>考试周前两周仅开放白天时段</li></ul><p>使用前请在协会群填写预约表，每次最多 4 人一组；离开时请关闭设备、带走个人物品。机房内禁止饮食，遇到问题可联系当天值班的技术部同学。</p>',1,'协会公告',1,428,2,3,DATE_SUB(NOW(), INTERVAL 78 HOUR),DATE_SUB(NOW(), INTERVAL 78 HOUR)),
(5,2,'关于组织参加 2027 年蓝桥杯的通知','<p>各位同学：2027 年蓝桥杯全国软件和信息技术专业人才大赛校内选拔工作由软件协会协助组织，现将有关事项通知如下。</p><h3>报名对象与组别</h3><ul><li>具有正式学籍的在校本科生</li><li>软件类：C/C++、Java、Python 程序设计组</li><li>电子类：单片机、嵌入式组别（另行通知）</li></ul><p>协会将安排 4 次集中培训，内容包括基础算法、真题演练与模拟赛，均由算法组学长带队。请有意参赛的同学在 12 月底前完成校内预报名，具体赛程以大赛官网为准。</p><blockquote>培训不收费，名额有限，优先保证能全程参加模拟赛的同学。</blockquote>',1,'协会公告',1,512,3,3,DATE_SUB(NOW(), INTERVAL 100 HOUR),DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(6,4,'Java 17 + Spring Boot 2.7：协会博客技术栈升级手记','<p>协会博客 SW-Blog 原来跑在 Java 8 + Spring Boot 2.4 上，依赖偏老、本地也经常因为 JDK 版本不一致跑不起来。这学期我们做了一次克制的升级，把整个技术栈搬到 LTS 组合上，业务代码几乎没动。</p><h3>升级清单</h3><ul><li>JDK 8 → JDK 17（LTS）</li><li>Spring Boot 2.4.0 → 2.7.18（2.x 最终稳定版）</li><li>MyBatis starter 2.1.3 → 2.3.2，MySQL 驱动显式指定 8.0.33</li></ul><h3>踩过的三个坑</h3><p>其一，2.7 不再托管 mysql:mysql-connector-java 的版本，必须显式写版本；其二，ErrorController 的错误属性接口换成了 ErrorAttributeOptions；其三，Thymeleaf 对带前导斜杠的视图名解析变严格，控制器里 "/admin/login" 要改成 "admin/login"。</p><p>为什么不上 Spring Boot 3？因为那要把 javax.* 全量换成 jakarta.*，属于重构而不是升级。对教学项目来说，停在 2.7 是更合适的选择。</p>',2,'技术分享',1,980,6,5,DATE_SUB(NOW(), INTERVAL 5 HOUR),DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(7,3,'Git 协作入门：协会项目组最常用的 8 条命令','<p>每年新人进项目组，最先卡住的往往不是代码，而是 Git。这篇把协会协作流程里真正高频的命令整理成一张清单，照着做基本不会出事。</p><h3>日常八条</h3><ul><li>git clone：拉仓库（走校园网代理的同学记得配代理）</li><li>git checkout -b feature/xxx：永远新建分支再改</li><li>git status / git diff：提交前先看清楚改了什么</li><li>git add -p：按块暂存，别一把梭</li><li>git commit -m：写清楚「做了什么」而不是「update」</li><li>git pull --rebase：同步主干，减少无意义的 merge</li><li>git push：推自己的分支</li><li>发起 Pull Request：等一次 code review 再合并</li></ul><blockquote>最重要的一条规矩：不要直接往 main 上 push。踩过一次坑就记住了。</blockquote>',2,'技术分享',1,756,5,4,DATE_SUB(NOW(), INTERVAL 30 HOUR),DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(8,4,'MySQL 索引踩坑记：一次慢查询的优化过程','<p>这周给博客首页的帖子列表做了一次优化：数据量只有几万行时页面就要 1 秒多，明显不对。记录一下排查过程。</p><h3>定位问题</h3><p>用 EXPLAIN 看列表查询，发现按分类筛选 + 按时间排序时走了全表扫描，type 是 ALL。原因是只给主键建了索引，where 条件里的 post_status、post_category_id 和排序字段 create_time 都没有可用索引。</p><h3>处理方式</h3><ul><li>建一个 (post_status, post_category_id, create_time) 的联合索引，兼顾筛选与排序</li><li>列表只查需要的列，正文 BLOB 留到详情页再读</li><li>分页改用游标思路，避免深翻页时 offset 越来越大</li></ul><p>改完同样的查询降到 20ms 以内。结论很朴素：先看执行计划，再谈加索引，别凭感觉。</p>',2,'技术分享',1,688,4,3,DATE_SUB(NOW(), INTERVAL 52 HOUR),DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(9,5,'前端入门路线：从 HTML 到 Vue3 的四周计划','<p>经常有同学问「想做网页该从哪开始」。这是技术部给新人排的四周入门路线，目标不是背 API，而是能独立把协会活动页做出来。</p><h3>周计划</h3><ul><li>第 1 周：HTML 语义化 + CSS 盒模型与 Flex 布局，仿一个静态页面</li><li>第 2 周：JavaScript 基础、DOM 操作与事件，做一个待办清单</li><li>第 3 周：fetch 调接口、模块化，理解前后端怎么连起来</li><li>第 4 周：Vue3 组件与状态，接上协会博客的帖子列表接口</li></ul><p>配套资料放在「学习资源」板块。建议每周边学边写点东西，第四周直接给协会博客提一个小 PR，比刷十套教程有用。</p>',2,'技术分享',1,543,3,3,DATE_SUB(NOW(), INTERVAL 68 HOUR),DATE_SUB(NOW(), INTERVAL 68 HOUR)),
(10,3,'用 Docker 把协会项目一键跑起来','<p>每次沙龙最耗时的不是讲代码，而是帮大家配环境。这学期我们把协会的几个教学项目都做了容器化，本机只要装 Docker，一条命令就能起完整环境。</p><p>基本思路：应用镜像基于 JDK 17，数据库用官方 MySQL 8 镜像并挂载初始化 SQL，通过 docker compose 把端口、卷和网络一次编排好。新人不再需要手工建库、改配置。</p><blockquote>注意：容器里的数据卷要单独备份，别把数据库当一次性环境用。</blockquote>',2,'技术分享',1,402,2,2,DATE_SUB(NOW(), INTERVAL 88 HOUR),DATE_SUB(NOW(), INTERVAL 88 HOUR)),
(11,7,'大二该选前端还是后端？协会学长来聊聊','<p>大二上，课内只学了 C 和一点 Java Web，最近在纠结往前端还是后端走。两边都试过一点，前端做页面反馈快，后端写接口感觉更「硬核」，但都不算深入。想听听协会学长学姐当年是怎么选的。</p><p>补充一点背景：以后大概率想留在本地做开发，暂时没有读研打算，希望大三能找到一段靠谱的实习。</p>',5,'问答讨论',1,1120,8,6,DATE_SUB(NOW(), INTERVAL 3 HOUR),DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(12,2,'考研还是就业？软件工程学生的两条路','<p>最近被问得最多的问题。作为指导老师，我的建议是先想清楚「你想在三年里获得什么」，而不是跟风。</p><h3>可以从三个角度看</h3><ul><li>你更喜欢工程落地还是系统性的理论学习</li><li>目标岗位对学历是否有硬门槛</li><li>未来两三年你愿意投入的时间与试错成本</li></ul><p>两条路并不互斥：无论哪条，把一门语言、一个完整项目、数据结构与数据库基础打扎实，都不会白费。协会的项目组和竞赛队对两边同学都开放，先动手做一学期再决定也不迟。</p>',5,'问答讨论',1,856,5,5,DATE_SUB(NOW(), INTERVAL 32 HOUR),DATE_SUB(NOW(), INTERVAL 32 HOUR)),
(13,8,'第一次参加 Hackathon，需要提前准备什么','<p>报名了下个月的校园黑客松，队里四个人两个大一。除了会写点 Python 和一点前端，完全没经验，想问下需要提前准备什么？</p>',5,'问答讨论',1,466,3,2,DATE_SUB(NOW(), INTERVAL 55 HOUR),DATE_SUB(NOW(), INTERVAL 55 HOUR)),
(14,2,'第 11 届程序设计竞赛圆满落幕：获奖名单与赛题解析','<p>第 11 届程序设计竞赛于上周日在信息学院实验室顺利结束，共有 86 名同学参赛，覆盖大一到大四。感谢算法组与活动部同学的统筹和出题。</p><h3>赛况速览</h3><ul><li>一等奖 3 组，二等奖 6 组，三等奖 12 组</li><li>最高通过题数 5 题，全场共提交 412 次</li><li>最快通过：A 题，开赛后 6 分钟</li></ul><p>完整获奖名单已贴在学院公告栏，赛题解析与参考代码由算法组整理后发布在「学习资源」板块。没有发挥好的同学别灰心，热身赛和培训会持续开放。</p>',3,'活动回顾',1,921,5,4,DATE_SUB(NOW(), INTERVAL 74 HOUR),DATE_SUB(NOW(), INTERVAL 74 HOUR)),
(15,5,'技术沙龙回顾：一场关于 AI 辅助编程的圆桌','<p>上周沙龙我们把话题交给了在场同学：AI 编码助手到底该不该在学习阶段用？圆桌讨论了两小时，整理几个比较有共识的观点。</p><ul><li>可以用来解释陌生概念和生成样板代码，但不要直接复制不理解的实现</li><li>调试仍要自己走一遍：能讲清每一步为什么，才算真的会</li><li>作业与竞赛请遵守各自的规则，别把工具当成答案</li><li>更值得练的是「把需求拆清楚」的能力，这恰恰是 AI 替不了的</li></ul><p>现场还演示了用助手给一段遗留代码补注释、找边界条件的过程。下次沙龙会做一次「不用 AI」的代码复盘，欢迎继续来聊。</p>',3,'活动回顾',1,587,3,3,DATE_SUB(NOW(), INTERVAL 96 HOUR),DATE_SUB(NOW(), INTERVAL 96 HOUR)),
(16,8,'迎新破冰活动照片合集与感谢名单','<p>九月迎新破冰活动结束有一阵子了，照片终于整理完。破冰、分组小游戏、协会项目展示，还有最后的全场合影，都在协会云盘相册里。</p><p>特别感谢活动部的同学布置场地、技术部同学连夜把展示用的小项目跑起来，也谢谢每一位到场的新同学。协会后面还有技术沙龙、竞赛培训与项目实践，期待和大家一起把这一年过得有意思。</p>',3,'活动回顾',1,372,2,2,DATE_SUB(NOW(), INTERVAL 118 HOUR),DATE_SUB(NOW(), INTERVAL 118 HOUR)),
(17,2,'协会推荐：计算机专业必读的 12 本书与公开课','<p>整理了一份协会内部传了几届的书单，尽量只留真正适合本科阶段、且能读完的书。顺序按学习阶段排，不必一次买齐。</p><h3>基础阶段</h3><ul><li>《计算机科学概论》：先建立整体地图</li><li>《C 程序设计语言》：理解内存与过程式思维</li><li>《数据结构与算法分析》：配合刷题一起看</li></ul><h3>进阶阶段</h3><ul><li>《深入理解计算机系统》：把程序和系统连起来</li><li>《计算机网络：自顶向下方法》</li><li>《数据库系统概念》</li><li>《代码整洁之道》与《重构》：写得出之后，开始写得好</li></ul><h3>公开课</h3><p>中国大学 MOOC 上的数据结构、操作系统，以及 MIT 的 Missing Semester（Shell、Git、工具链）都很值得看。协会每学期会组织一次读书分享，欢迎带着问题来。</p>',4,'学习资源',1,1105,5,5,DATE_SUB(NOW(), INTERVAL 150 HOUR),DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(18,4,'2026 秋学期学习路线图：从 C 语言到 Web 项目','<p>给这学期加入协会的新同学排的一条主线：从课内的 C 语言出发，用一个学期走到能独立写出一个可部署的 Web 小项目。</p><ul><li>第 1-4 周：C 语言基础 + 简单算法题，每周 5 题</li><li>第 5-8 周：Java 语法与面向对象，配一个控制台小工具</li><li>第 9-12 周：MySQL 与 SQL 练习，理解表设计</li><li>第 13-16 周：Spring Boot + Thymeleaf，把工具改造成 Web 应用</li><li>期末：部署上线，写一篇复盘发到本博客「项目展示」板块</li></ul><p>路线图只是参考，进度跟不上没关系，协会每周沙龙都可以答疑。关键是把每周写的代码真的提交到仓库里。</p>',4,'学习资源',1,803,2,3,DATE_SUB(NOW(), INTERVAL 220 HOUR),DATE_SUB(NOW(), INTERVAL 220 HOUR)),
(19,3,'SW-Blog 官方博客开源：架构与二次开发指南','<p>SW-Blog 是协会自己维护的官方博客系统，也是新成员练手的主要项目。代码已在 GitHub 开源，欢迎提 Issue 和 Pull Request。</p><h3>技术架构</h3><ul><li>后端：Java 17 + Spring Boot 2.7.18 + MyBatis</li><li>页面：Thymeleaf 模板 + layui</li><li>数据库：MySQL 8，初始化脚本见仓库 SW-SQL.sql</li><li>构建：Maven，一条 clean package 打成可执行 jar</li></ul><h3>本地跑起来</h3><p>装好 JDK 17 与 MySQL 8，导入 SW-SQL.sql，按 application.properties 配置数据库连接，然后启动主类 SWBlogApplication，浏览器访问 localhost:8080 即可。仓库 README 里有更完整的步骤与常见问题。</p><h3>适合练手的方向</h3><p>给帖子加标签、把头像上传到对象存储、给后台加数据看板、或者把首页改成前后端分离版本——都是大小合适的第一个 PR。</p><blockquote>提交前记得跑一遍构建，并说明改动目的。协会每周会集中 review 一次新人 PR。</blockquote>',6,'项目展示',1,1260,7,6,DATE_SUB(NOW(), INTERVAL 8 HOUR),DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(20,1,'协会三大部门介绍与新人第一周任务清单','<p>欢迎新同学！这份清单帮你快速知道协会在做什么、以及加入后第一周该干些什么。</p><h3>三个部门</h3><ul><li>技术部：维护协会博客与教学项目，组织技术沙龙</li><li>算法部：竞赛训练、周赛题解与校队选拔</li><li>活动部：讲座、招新、宣传与内容运营</li></ul><h3>第一周任务</h3><ol><li>在本博客注册账号，发一篇自我介绍</li><li>加入协会群，认领一位带教学长学姐</li><li>把 SW-Blog 在本地跑起来（见「项目展示」板块）</li><li>选一个感兴趣的板块，读三篇历史文章</li></ol><p>不用急着证明什么，先把环境和人认熟。有任何问题都可以在「问答讨论」区发帖。</p>',7,'招新纳新',1,690,3,3,DATE_SUB(NOW(), INTERVAL 260 HOUR),DATE_SUB(NOW(), INTERVAL 260 HOUR)),
(21,4,'记一次表单重复提交：按钮防抖与后端幂等','<p>昨天帮新人调一个发帖重复提交的问题：网有点卡，按钮连点两下，结果同一条帖子发了两次。前端防抖只是体验优化，真正兜底还得靠后端。</p><h3>现象与定位</h3><ul><li>前端没有禁用按钮，请求返回前还能继续点</li><li>后端接口没有做幂等判断，每次都直接 insert</li></ul><h3>处理方式</h3><p>前端在请求发出后给按钮加 loading 并置灰，回来后再恢复；后端用「用户 + 标题 + 短时间窗」做一次重复判定，或者给表单带一次性 token。教学项目里先做前端防抖 + 简单重复校验就够了。</p>',2,'技术分享',1,760,3,3,DATE_SUB(NOW(), INTERVAL 6 HOUR),DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(22,15,'学 Java 之前，一定要先把 C 语言学透吗？','<p>大一刚接触编程，课内正在学 C，但协会里很多同学直接上手 Java。想问下：C 基础没打牢就转 Java 会不会有隐患？还是说边学 Java 边补 C 也可以？</p><p>目前指针、结构体这些概念有点模糊，循环和数组还行。</p>',5,'问答讨论',1,430,4,2,DATE_SUB(NOW(), INTERVAL 10 HOUR),DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(23,5,'整理了一批免费的前端练手站点和作品集素材','<p>带前端小组时收集的站点，按「临摹 → 小组件 → 整页」分了三层，适合零基础循序渐进。</p><ul><li>临摹：各种落地页、卡片布局，先还原样式再想交互</li><li>组件：导航、弹窗、待办、表单校验，拆成独立小块</li><li>整页：活动报名页、个人主页，练响应式与状态管理</li></ul><p>素材图可以用免费商用图库，注意别直接搬别人的整站设计。做出来的小项目都可以发到本博客「项目展示」板块。</p>',4,'学习资源',1,610,3,4,DATE_SUB(NOW(), INTERVAL 18 HOUR),DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(24,9,'课设做了一个班级答疑互助站，分享后端实现思路','<p>这学期课设和两位同学做了一个班级答疑互助平台：学生提问、助教回答、按课程归档。我负责后端，把接口和表结构整理一下。</p><h3>主要模块</h3><ul><li>用户与角色：学生 / 助教 / 管理员</li><li>问题发布、回答、点赞与排序</li><li>按课程标签筛选，简单的全文模糊匹配</li></ul><p>踩坑最多的是回答数和点赞数的实时统计，一开始在代码里 count，后来改成冗余字段维护。项目还没上线，等整理好 README 再把仓库链接贴上来。</p>',6,'项目展示',1,520,4,3,DATE_SUB(NOW(), INTERVAL 26 HOUR),DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(25,14,'11 月界面设计 workshop：从草稿到可落地的页面','<p>上周设计方向的 workshop 来了二十多位同学，从零画了一张活动报名页的草图，再一步步调整层级、配色和圆角。</p><p>现场比较有共识的几点：先定信息主次再谈好看；配色控制在主色 + 中性色 + 一个点缀色；组件间距统一成一套刻度，页面会立刻整齐很多。照片和练习稿已存在协会云盘，没到场的同学可以补看。</p>',3,'活动回顾',1,380,3,2,DATE_SUB(NOW(), INTERVAL 34 HOUR),DATE_SUB(NOW(), INTERVAL 34 HOUR)),
(26,16,'MySQL 里 char 和 varchar 到底怎么选？','<p>刚学到字段类型，有点分不清：char(10) 和 varchar(10) 不都是存字符串吗？学号、手机号这种定长的该用哪个？变长的备注又该用哪个？</p>',5,'问答讨论',1,350,4,2,DATE_SUB(NOW(), INTERVAL 40 HOUR),DATE_SUB(NOW(), INTERVAL 40 HOUR)),
(27,13,'把个人项目部署到云服务器的完整流程记录','<p>把协会的一个小工具从本地搬到了云服务器，记录全过程，给打算第一次部署的同学参考。</p><h3>步骤</h3><ul><li>买轻量服务器，选好系统，用密钥登录而非密码</li><li>装 JDK / 运行环境，把 jar 包传上去</li><li>写 systemd 服务托管进程，开机自启、崩溃自动重启</li><li>配防火墙端口，域名解析到服务器，再上 HTTPS</li></ul><p>最容易卡住的是安全组和本地连接不通的问题，先从本机 telnet 端口一步步排查。数据库不要直接暴露公网。</p>',2,'技术分享',1,690,3,3,DATE_SUB(NOW(), INTERVAL 52 HOUR),DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(28,20,'备考研究生期间，还适合留在协会项目组做开发吗？','<p>大四备考中，但之前在协会项目组待了两年，有点舍不得退。想问下过来人：备考这一年还有必要继续参与项目吗？如果留，怎么控制投入时间？</p>',8,'其它',1,470,4,2,DATE_SUB(NOW(), INTERVAL 60 HOUR),DATE_SUB(NOW(), INTERVAL 60 HOUR)),
(29,17,'用 Python 抓了一点公开课程评论，简单做了词云','<p>课程评价数据不多，练手性质。整体流程：请求接口拿到 JSON → 清洗去噪 → 中文分词 → 统计词频 → 用词云库画图。</p><p>中文分词是最绕的一步，英文直接按空格切，中文要先分词再过滤停用词。数据量小，没有上数据库，结果直接存成图片。后续想加一个按课程筛选的小页面。</p>',2,'技术分享',1,420,3,2,DATE_SUB(NOW(), INTERVAL 70 HOUR),DATE_SUB(NOW(), INTERVAL 70 HOUR)),
(30,18,'安卓入门：先学原生 Kotlin 还是直接上 Flutter？','<p>想做移动端方向，看了点教程，原生 Kotlin 和 Flutter 都有人推。协会里有移动端经验的学长学姐建议怎么选？以后主要想做校园类小应用。</p>',5,'问答讨论',1,390,4,2,DATE_SUB(NOW(), INTERVAL 80 HOUR),DATE_SUB(NOW(), INTERVAL 80 HOUR)),
(31,6,'周赛题解第 7 期：二分与双指针的常见套路','<p>本期周赛三道题都围绕查找与区间遍历，集中讲二分和双指针。</p><ul><li>二分：先分清「找值」还是「找边界」，边界要判断收缩方向</li><li>双指针：快慢指针处理有序数组，左右指针处理区间配对</li><li>常见坑：死循环条件、指针越界、忘记先排序</li></ul><p>题面和参考代码放在资源网盘，建议先自己写一遍再看题解。下周周赛会加一道简单的滑动窗口。</p>',4,'学习资源',1,560,3,3,DATE_SUB(NOW(), INTERVAL 90 HOUR),DATE_SUB(NOW(), INTERVAL 90 HOUR)),
(32,10,'响应式活动报名页：纯 HTML / CSS / JS 实现','<p>练手项目，一个活动报名落地页，没有用框架。移动端、平板、桌面三档断点都做了适配，表单带基础校验。</p><p>重点放在 CSS：Flex 排版、断点切换、按钮与输入框的状态样式。JS 只做了表单校验和报名人数的本地统计。代码和页面截图都在仓库，欢迎提建议。</p>',6,'项目展示',1,480,3,2,DATE_SUB(NOW(), INTERVAL 100 HOUR),DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(33,1,'12 月机房值班表与年终项目收尾安排','<p>12 月机房值班已排好，工作日晚和周末都有技术部同学在岗。年终项目请各小组在 12 月 20 日前完成功能收尾，25 日前提交项目复盘与仓库整理情况。</p><ul><li>值班问题优先在协会群反馈</li><li>未完成的功能不必硬上线，先记录到 Issue</li><li>复盘内容包括：做了什么、卡在哪、下学期怎么改进</li></ul>',1,'协会公告',1,530,3,2,DATE_SUB(NOW(), INTERVAL 110 HOUR),DATE_SUB(NOW(), INTERVAL 110 HOUR)),
(34,7,'代码总是抄完就忘，怎么才能形成自己的记忆？','<p>跟着教程敲能跑，但过两天自己写就又不会了。感觉一直在抄，没有真正学会。想问问大家是怎么把例子变成自己代码的？</p>',5,'问答讨论',1,440,4,2,DATE_SUB(NOW(), INTERVAL 120 HOUR),DATE_SUB(NOW(), INTERVAL 120 HOUR)),
(35,3,'一次 Code Review 里，我们反复讨论的命名问题','<p>这次 review 主要不是挑语法，而是讨论命名。几个常见分歧：变量名要不要带类型前缀、函数名要不要把参数都说全、缩写到什么程度算合适。</p><p>我们的结论：名字先服务可读性，短名只在作用域很小的时候用；函数名说清「做什么」，别把实现细节塞进名字；大家都认识的缩写可以保留，生僻缩写要展开。代码是给人读的，编译器不在乎变量好不好听。</p>',2,'技术分享',1,370,3,2,DATE_SUB(NOW(), INTERVAL 130 HOUR),DATE_SUB(NOW(), INTERVAL 130 HOUR)),
(36,19,'黑客松赛前组队沟通会：需求是怎么定下来的','<p>赛前沟通会主要解决「四个人想做的东西不一样」的问题。我们用一页纸把目标用户、核心场景、最小可用版本写下来，再砍掉所有锦上添花的功能。</p><p>比较关键的一步：先定「不做什么」。原型只保留一条主流程，其余想法记到备选清单里，比赛时间内优先保证主流程能跑通。组队分工按前端、后端、设计、演示拆开，每人清楚自己的交付物。</p>',3,'活动回顾',1,330,3,2,DATE_SUB(NOW(), INTERVAL 140 HOUR),DATE_SUB(NOW(), INTERVAL 140 HOUR)),
(37,2,'推荐几本对本科生友好的操作系统入门读物','<p>操作系统概念抽象，教材普遍偏厚。按入门顺序推荐几本，搭配 MOOC 一起看效果更好。</p><ul><li>入门：先读一本通俗的导论，建立进程、内存、文件系统的整体地图</li><li>进阶：再啃教材里的同步、调度、虚拟内存章节</li><li>实践：配合 Linux 命令和简单的系统调用练习</li></ul><p>不必一上来就死磕源码，先把概念和为什么需要这些机制搞清楚。协会每学期会组织一次 OS 读书分享。</p>',4,'学习资源',1,510,3,3,DATE_SUB(NOW(), INTERVAL 150 HOUR),DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(38,12,'大家平时用什么工具管理编程知识点和错题？','<p>想整理一套自己的知识库：课程笔记、踩过的坑、算法错题都想归到一处。现在散在聊天记录和几个文档里，找起来很痛苦。想问问大家用什么笔记工具，是本地 Markdown 还是在线文档？</p>',8,'其它',1,290,4,2,DATE_SUB(NOW(), INTERVAL 165 HOUR),DATE_SUB(NOW(), INTERVAL 165 HOUR)),
(39,4,'MyBatis 里 #{} 和 ${} 的区别与安全注意事项','<p>新人最常问的两个占位符，这里一次性说清。</p><ul><li>#{} 是预编译参数，会用 ? 占位，值作为参数传入，能防 SQL 注入</li><li>${} 是直接字符串拼接，拼什么就是什么，有注入风险</li><li>表名、排序字段这种无法用参数占位的场景才考虑用 ${}，且必须先白名单校验</li></ul><p>记住默认用 #{}；看到 ${} 先确认拼接内容是否可控。排序字段这类可以在 Java 层限定好允许的值再拼进 SQL。</p>',2,'技术分享',1,580,3,3,DATE_SUB(NOW(), INTERVAL 180 HOUR),DATE_SUB(NOW(), INTERVAL 180 HOUR)),
(40,8,'零基础进项目组能分到任务吗，怕拖大家后腿','<p>刚入会不久，看项目组的代码很多看不懂，担心分到任务也做不完。想问下新人一般从什么任务开始，会不会因为基础差被落下？</p>',5,'问答讨论',1,360,4,2,DATE_SUB(NOW(), INTERVAL 195 HOUR),DATE_SUB(NOW(), INTERVAL 195 HOUR)),
(41,13,'给博客加了健康检查脚本和定时备份','<p>运维方向的小练习：给协会博客写了两个脚本。一个健康检查，定时访问首页和接口，异常就往群里发通知；另一个把数据库导出打包，按日期保留最近一周。</p><p>脚本挂在 crontab 上，日志单独记录。思路不复杂，但把「服务挂了能发现、数据丢了能找回」这两件事补上，心里踏实很多。脚本会整理进项目仓库的 deploy 目录。</p>',6,'项目展示',1,340,3,2,DATE_SUB(NOW(), INTERVAL 210 HOUR),DATE_SUB(NOW(), INTERVAL 210 HOUR)),
(42,11,'图论入门顺序：从最短路到最小生成树','<p>图论题目一开始容易觉得乱，按下面顺序学比较顺。</p><ul><li>先理解邻接表 / 邻接矩阵怎么存图</li><li>遍历：DFS、BFS 能走通即可</li><li>最短路：单源用 Dijkstra，处理不了负权再看 Bellman-Ford</li><li>最小生成树：Prim 和 Kruskal 理解贪心思想即可</li></ul><p>每部分配 2-3 道基础题，比一次看大量课件有效。算法组周赛会按这个节奏出题。</p>',4,'学习资源',1,450,3,2,DATE_SUB(NOW(), INTERVAL 225 HOUR),DATE_SUB(NOW(), INTERVAL 225 HOUR)),
(43,5,'CSS 动画踩坑：要用 transform，而不是改宽度','<p>做展开收起动画时一开始改 width 和 height，结果掉帧、卡顿。换成 transform 之后平滑很多。</p><p>原因是改宽高会触发重排，浏览器要重新计算布局；transform 和 opacity 走合成层，不影响布局，动画更流畅。浮动、位移、缩放都优先用 transform，过渡时长和缓动再统一刻度。</p>',2,'技术分享',1,320,3,2,DATE_SUB(NOW(), INTERVAL 240 HOUR),DATE_SUB(NOW(), INTERVAL 240 HOUR)),
(44,1,'年终总结征集：这一年你在协会学到了什么','<p>年末想征集一波大家的真实感受：这一年在协会做过什么项目、参加过哪些活动、学会了什么，或者踩过哪些印象深刻的坑。</p><p>可以是一段文字，也可以配一两张截图。我们会整理成一篇年终回顾发到博客，匿名也可以。欢迎在本帖评论区留言，或者直接发私信给活动部。</p>',3,'活动回顾',1,260,3,2,DATE_SUB(NOW(), INTERVAL 255 HOUR),DATE_SUB(NOW(), INTERVAL 255 HOUR)),
(45,17,'走数据分析方向，Java 需要学到多深？','<p>以后想偏数据分析、后端取数这一块。想问下 Java 要学到什么程度够用？是要把 Spring 那套都掌握，还是会写接口、能操作数据库就行？</p>',5,'问答讨论',1,310,4,2,DATE_SUB(NOW(), INTERVAL 270 HOUR),DATE_SUB(NOW(), INTERVAL 270 HOUR));

/* v3.2.0 演示数据：slug 用 post_id 回填，摘要取正文纯文本前 80 字 */
UPDATE `tb_sw_blog_post` SET `post_slug` = CONCAT('post-', `post_id`) WHERE `post_slug`='';
UPDATE `tb_sw_blog_post` SET `post_summary` = LEFT(REPLACE(REPLACE(REPLACE(REPLACE(`post_content`,'<p>',''),'</p>',''),'<h3>',''),'</h3>',''),80) WHERE `post_summary`='';

/* ---------- v3.2.0 标签演示数据 ---------- */
INSERT INTO `tb_sw_blog_tag` (`tag_name`,`tag_slug`) VALUES
  ('Java','java'),('Spring Boot','spring-boot'),('前端','frontend'),('算法','algorithm'),
  ('数据库','database'),('Git','git'),('运维','devops'),('协会活动','event');
INSERT INTO `tb_sw_blog_post_tag` (`post_id`,`tag_id`) VALUES
  (6,1),(6,2),(7,6),(8,5),(9,3),(19,1),(19,2),(21,1),(24,2),(27,7),
  (31,4),(37,1),(39,5),(43,3),(1,8),(2,4),(14,4),(25,3);

/* ---------- v3.2.0 站点配置 ---------- */
INSERT INTO `tb_sw_blog_site_config` (`config_key`,`config_value`,`config_desc`) VALUES
  ('site_name','SW-Blog','站点名称'),
  ('site_subtitle','软件协会官方博客','站点副标题'),
  ('site_description','信息学院软件协会官方博客，记录技术分享、活动回顾与协会成长','站点SEO描述'),
  ('site_keywords','软件协会,SW-Blog,Java,Spring Boot,技术分享,校园博客','站点SEO关键词'),
  ('footer_text','信息学院软件协会官方博客','页脚文案'),
  ('icp_no','','ICP备案号'),
  ('comment_audit','0','评论是否先审后发 0否 1是'),
  ('sensitive_words','广告,兼职,刷单,加群,博彩,赌博,代考,代写','敏感词，英文逗号分隔'),
  ('mail_enabled','0','站内通知是否同时发邮件 0否 1是（需配置下方 SMTP 参数）'),
  ('mail_host','','SMTP 服务器地址，如 smtp.qq.com'),
  ('mail_port','465','SMTP 端口，SSL 常用 465，STARTTLS 常用 587'),
  ('mail_username','','SMTP 登录账号'),
  ('mail_password','','SMTP 授权码（不在页面明文回显）'),
  ('mail_from','','发件人邮箱，留空则使用 mail_username'),
  ('mail_ssl','1','是否使用 SSL/TLS 1是 0否'),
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
  ('auto_mod_reject_history','2','历史被拒次数达到该值强制转人工'),
  ('subscription_enabled','0','读者邮件订阅开关 0关闭 1开启（需同时配置 SMTP 邮件）'),
  ('comment_fold_threshold','0','评论点赞数低于该值自动折叠（默认0不折叠）'),
  ('analytics_enabled','1','站点数据分析开关 0关闭 1开启');

/* ---------- v3.4.0 勋章定义 ---------- */
INSERT INTO `tb_sw_blog_badge` (`badge_code`,`badge_name`,`badge_desc`,`badge_icon`,`badge_color`) VALUES
  ('first_post','初试锋芒','发布第一篇通过审核的文章','✎','#6038A1'),
  ('post_10','笔耕不辍','累计发布 10 篇文章','✦','#2F7FD1'),
  ('comment_10','热心互动','累计发表 10 条评论','✧','#00897B'),
  ('points_100','冉冉新星','社区积分达到 100','★','#E65100'),
  ('points_500','社区中坚','社区积分达到 500','✪','#C62828'),
  ('followers_10','人气伙伴','获得 10 位关注者','♥','#AD1457'),
  ('old_timer','元老成员','加入协会博客满 180 天','◆','#4527A0');

INSERT INTO `tb_sw_blog_schema_meta` (`meta_key`,`meta_value`) VALUES
  ('p2_v8_migrated','v3.4.0'),('p3_v9_migrated','v3.5.0'),('p3_v10_migrated','v3.7.0');

/* ---------- 评论（post_comments 与实际条数一致） ---------- */
INSERT INTO `tb_post_comment` (`comment_id`,`post_id`,`comment_user_id`,`comment_body`,`parent_comment_user_id`,`comment_create_time`,`is_deleted`) VALUES
(1,1,8,'已经报名技术部啦，期待！',0,DATE_SUB(NOW(), INTERVAL 25 HOUR),0),
(2,1,7,'大一零基础可以报吗？',0,DATE_SUB(NOW(), INTERVAL 24 HOUR),0),
(3,1,1,'可以的，我们会安排新人培训计划～',7,DATE_SUB(NOW(), INTERVAL 23 HOUR),0),
(4,1,6,'请问面试会考算法吗？',0,DATE_SUB(NOW(), INTERVAL 22 HOUR),0),
(5,1,8,'帮室友问：非计算机专业能参加吗？',0,DATE_SUB(NOW(), INTERVAL 21 HOUR),0),
(6,2,6,'热身赛题目难度大概是什么量级？',0,DATE_SUB(NOW(), INTERVAL 47 HOUR),0),
(7,2,4,'算法组会开赛前辅导吗，想去蹭课',0,DATE_SUB(NOW(), INTERVAL 46 HOUR),0),
(8,2,6,'会的，周日晚机房见～',4,DATE_SUB(NOW(), INTERVAL 45 HOUR),0),
(9,2,8,'第一次参加，有点紧张哈哈',0,DATE_SUB(NOW(), INTERVAL 44 HOUR),0),
(10,3,7,'刚装好 JDK，蹲一个现场！',0,DATE_SUB(NOW(), INTERVAL 61 HOUR),0),
(11,3,5,'会讲前端模板吗？想顺便问下页面美化',0,DATE_SUB(NOW(), INTERVAL 60 HOUR),0),
(12,3,4,'会简单带一下 Thymeleaf 的写法',5,DATE_SUB(NOW(), INTERVAL 59 HOUR),0),
(13,3,8,'可以带同学一起去吗',0,DATE_SUB(NOW(), INTERVAL 58 HOUR),0),
(14,4,8,'周末也开放太好了，刷题有着落了',0,DATE_SUB(NOW(), INTERVAL 77 HOUR),0),
(15,4,3,'提醒下：离开记得关显示器电源～',0,DATE_SUB(NOW(), INTERVAL 76 HOUR),0),
(16,5,6,'Java 组备赛资料有推荐吗？',0,DATE_SUB(NOW(), INTERVAL 99 HOUR),0),
(17,5,2,'培训时会统一发历年真题与题单',6,DATE_SUB(NOW(), INTERVAL 98 HOUR),0),
(18,5,8,'大一下可以报名吗？',0,DATE_SUB(NOW(), INTERVAL 97 HOUR),0),
(19,6,3,'总结得很清楚，建议放进新人必读',0,DATE_SUB(NOW(), INTERVAL 4 HOUR),0),
(20,6,7,'所以本地要装 JDK 17 对吗？',0,DATE_SUB(NOW(), INTERVAL 3 HOUR),0),
(21,6,4,'对，别用 IDEA 自带的 Java 25',7,DATE_SUB(NOW(), INTERVAL 2 HOUR),0),
(22,6,8,'原来我报错是视图名带斜杠…感谢',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(23,6,5,'前端模板那边需要注意什么？',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(24,6,2,'这版改动控制得不错，保持可维护性',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(25,7,8,'终于有人讲 rebase 了，之前一直只会 merge',0,DATE_SUB(NOW(), INTERVAL 29 HOUR),0),
(26,7,7,'请问 commit message 有格式要求吗',0,DATE_SUB(NOW(), INTERVAL 28 HOUR),0),
(27,7,3,'协会统一用「模块: 简述」，够用就好',7,DATE_SUB(NOW(), INTERVAL 27 HOUR),0),
(28,7,5,'建议加一节如何回滚，太需要了',0,DATE_SUB(NOW(), INTERVAL 26 HOUR),0),
(29,7,6,'收藏了，下周带新人过一遍',0,DATE_SUB(NOW(), INTERVAL 25 HOUR),0),
(30,8,7,'联合索引的字段顺序是怎么定的？',0,DATE_SUB(NOW(), INTERVAL 51 HOUR),0),
(31,8,4,'等值条件在前、范围/排序字段在后',7,DATE_SUB(NOW(), INTERVAL 50 HOUR),0),
(32,8,3,'EXPLAIN 真的该早点学，血泪教训',0,DATE_SUB(NOW(), INTERVAL 49 HOUR),0),
(33,8,2,'可以补充下深分页的写法吗',0,DATE_SUB(NOW(), INTERVAL 48 HOUR),0),
(34,9,8,'刚好零基础，照着这个开始了',0,DATE_SUB(NOW(), INTERVAL 67 HOUR),0),
(35,9,7,'第二周的 DOM 部分有示例仓库吗',0,DATE_SUB(NOW(), INTERVAL 66 HOUR),0),
(36,9,5,'有，我整理好会发到资源板块',7,DATE_SUB(NOW(), INTERVAL 65 HOUR),0),
(37,10,4,'compose 文件在哪能看到？',0,DATE_SUB(NOW(), INTERVAL 87 HOUR),0),
(38,10,3,'在项目仓库的 deploy 目录，下周同步',4,DATE_SUB(NOW(), INTERVAL 86 HOUR),0),
(39,11,3,'先别急着分，两边都做一个完整项目再选，我当年就是这么过来的',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),0),
(40,11,7,'学长说的完整项目大概是什么规模？',3,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(41,11,3,'比如一个带登录、增删改查、部署上线的博客就够了',7,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(42,11,4,'建议先把一门语言学深，方向其实没那么早定型',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(43,11,5,'前端现在也要懂工程化和接口，不是只写页面了',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(44,11,2,'从就业角度看，基础（数据结构、网络、数据库）比方向选择重要得多',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(45,11,8,'同大二，蹲一个后续～',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(46,11,6,'可以先跟着算法组练练，顺带把代码能力练起来',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(47,12,7,'老师，实习和备考能同时准备吗？',0,DATE_SUB(NOW(), INTERVAL 31 HOUR),0),
(48,12,2,'可以，但要提前规划时间，别两头都只做一半',7,DATE_SUB(NOW(), INTERVAL 30 HOUR),0),
(49,12,8,'大一就开始想这个会不会太早',0,DATE_SUB(NOW(), INTERVAL 29 HOUR),0),
(50,12,3,'不早，先把基础课学好就是最稳的准备',8,DATE_SUB(NOW(), INTERVAL 28 HOUR),0),
(51,12,6,'竞赛经历对两条路都有帮助吗？',0,DATE_SUB(NOW(), INTERVAL 27 HOUR),0),
(52,13,3,'先定一个小到能做完的题目，别贪大；再提前把 Git、部署流程跑通',0,DATE_SUB(NOW(), INTERVAL 54 HOUR),0),
(53,13,8,'部署这块有推荐的最简方案吗？',3,DATE_SUB(NOW(), INTERVAL 53 HOUR),0),
(54,13,4,'一个静态站 + 一个简单接口就够，别一上来上微服务',8,DATE_SUB(NOW(), INTERVAL 52 HOUR),0),
(55,14,6,'D 题的题解什么时候出呀，卡了一整场',0,DATE_SUB(NOW(), INTERVAL 73 HOUR),0),
(56,14,2,'本周内算法组会逐题发布，先放思路版',6,DATE_SUB(NOW(), INTERVAL 72 HOUR),0),
(57,14,8,'第一次参赛，虽然没做出几题但很过瘾',0,DATE_SUB(NOW(), INTERVAL 71 HOUR),0),
(58,14,3,'志愿者同学的现场支持也很到位，点赞',0,DATE_SUB(NOW(), INTERVAL 70 HOUR),0),
(59,14,7,'明年一定再来',0,DATE_SUB(NOW(), INTERVAL 69 HOUR),0),
(60,15,7,'第 4 点太认同了，需求拆解才是难点',0,DATE_SUB(NOW(), INTERVAL 95 HOUR),0),
(61,15,4,'补注释那个演示挺实用，有录屏吗？',0,DATE_SUB(NOW(), INTERVAL 94 HOUR),0),
(62,15,5,'已上传到协会网盘，晚点发链接',4,DATE_SUB(NOW(), INTERVAL 93 HOUR),0),
(63,16,5,'照片拍得好好看！',0,DATE_SUB(NOW(), INTERVAL 117 HOUR),0),
(64,16,8,'已经在群里认领自己的合照了哈哈',0,DATE_SUB(NOW(), INTERVAL 116 HOUR),0),
(65,17,7,'Missing Semester 强烈推荐，工具链补得很及时',0,DATE_SUB(NOW(), INTERVAL 149 HOUR),0),
(66,17,8,'书单有电子版索引吗？',0,DATE_SUB(NOW(), INTERVAL 148 HOUR),0),
(67,17,2,'图书馆基本都能借到，协会也有一套流转的书',8,DATE_SUB(NOW(), INTERVAL 147 HOUR),0),
(68,17,6,'建议加一本算法竞赛入门，备赛用',0,DATE_SUB(NOW(), INTERVAL 146 HOUR),0),
(69,17,3,'已收藏，寒假计划有了',0,DATE_SUB(NOW(), INTERVAL 145 HOUR),0),
(70,18,8,'照着第 3 周了，节奏刚好',0,DATE_SUB(NOW(), INTERVAL 219 HOUR),0),
(71,18,7,'第 9 周的数据库部分有配套习题吗',0,DATE_SUB(NOW(), INTERVAL 218 HOUR),0),
(72,19,4,'架构图能不能补一张，新人看代码会更快',0,DATE_SUB(NOW(), INTERVAL 7 HOUR),0),
(73,19,3,'已记到 Issue，这周补上',4,DATE_SUB(NOW(), INTERVAL 6 HOUR),0),
(74,19,8,'照着 README 跑通了！第一次本地起 Spring Boot',0,DATE_SUB(NOW(), INTERVAL 5 HOUR),0),
(75,19,7,'我也想提 PR，从哪个模块开始比较合适？',0,DATE_SUB(NOW(), INTERVAL 4 HOUR),0),
(76,19,3,'建议先看帖子列表与详情页这两块，链路最短',7,DATE_SUB(NOW(), INTERVAL 3 HOUR),0),
(77,19,5,'前端模板那块我可以一起帮忙整理',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),0),
(78,19,2,'开源维护是很好的工程训练，鼓励大家参与',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(79,20,8,'第一周任务打卡完成 3/4，本地环境还差一点',0,DATE_SUB(NOW(), INTERVAL 259 HOUR),0),
(80,20,4,'环境卡住可以直接来机房，我们帮你看',8,DATE_SUB(NOW(), INTERVAL 258 HOUR),0),
(81,20,7,'自我介绍发好啦，请大家多指教',0,DATE_SUB(NOW(), INTERVAL 257 HOUR),0),
(82,21,7,'我们项目也遇到过，点一下冒两条',0,DATE_SUB(NOW(), INTERVAL 6 HOUR),0),
(83,21,4,'所以后端那层重复校验不能省',7,DATE_SUB(NOW(), INTERVAL 6 HOUR),0),
(84,21,15,'loading 状态一般写多久合适？',0,DATE_SUB(NOW(), INTERVAL 6 HOUR),0),
(85,22,2,'不用学透，先把变量、分支、循环、数组这些通用概念掌握就行',0,DATE_SUB(NOW(), INTERVAL 10 HOUR),0),
(86,22,15,'那指针这一块需要搞到什么程度？',2,DATE_SUB(NOW(), INTERVAL 10 HOUR),0),
(87,22,2,'能看懂简单的指针操作即可，后面学 Java 暂时用不到',15,DATE_SUB(NOW(), INTERVAL 10 HOUR),0),
(88,22,7,'我也是先学的 Java，回头补的 C，反而更清楚',0,DATE_SUB(NOW(), INTERVAL 10 HOUR),0),
(89,23,10,'第三个整页练习有没有参考稿？',0,DATE_SUB(NOW(), INTERVAL 18 HOUR),0),
(90,23,5,'我晚点把图包传到协会网盘，留言区放链接',10,DATE_SUB(NOW(), INTERVAL 18 HOUR),0),
(91,23,16,'收藏了，这个周末开始第一个',0,DATE_SUB(NOW(), INTERVAL 18 HOUR),0),
(92,24,3,'冗余计数记得在删除回答时同步扣减，容易漏',0,DATE_SUB(NOW(), INTERVAL 26 HOUR),0),
(93,24,9,'对，这个边界我们后来补了',3,DATE_SUB(NOW(), INTERVAL 26 HOUR),0),
(94,24,4,'模糊匹配那部分用的数据库 like 还是搜索引擎？',0,DATE_SUB(NOW(), INTERVAL 26 HOUR),0),
(95,24,9,'数据量小，先 like 凑合，后面再换',4,DATE_SUB(NOW(), INTERVAL 26 HOUR),0),
(96,25,10,'配色那部分能再讲下怎么挑点缀色吗？',0,DATE_SUB(NOW(), INTERVAL 34 HOUR),0),
(97,25,14,'一般从主色同明度里挑一个对比更强的，别太艳',10,DATE_SUB(NOW(), INTERVAL 34 HOUR),0),
(98,25,19,'产品视角看，层级清晰比装饰重要，认同',0,DATE_SUB(NOW(), INTERVAL 34 HOUR),0),
(99,26,4,'定长、长度基本一致的用 char，比如性别、状态码；长度不定的用 varchar',0,DATE_SUB(NOW(), INTERVAL 40 HOUR),0),
(100,26,16,'那手机号 11 位为什么常见用 varchar？',4,DATE_SUB(NOW(), INTERVAL 40 HOUR),0),
(101,26,4,'因为可能带前缀或前导零，而且 char 会补空格，处理起来麻烦',16,DATE_SUB(NOW(), INTERVAL 40 HOUR),0),
(102,26,7,'记住一个原则：按实际存储和是否需要前导零来选',0,DATE_SUB(NOW(), INTERVAL 40 HOUR),0),
(103,27,9,'日志一般放哪个目录，怎么切割？',0,DATE_SUB(NOW(), INTERVAL 52 HOUR),0),
(104,27,13,'先写到 logs 下，再用 logrotate 按天切',9,DATE_SUB(NOW(), INTERVAL 52 HOUR),0),
(105,27,4,'systemd 那段可以补个示例 service 文件',0,DATE_SUB(NOW(), INTERVAL 52 HOUR),0),
(106,28,3,'可以转为顾问角色，偶尔 review 一下代码，不必扛开发任务',0,DATE_SUB(NOW(), INTERVAL 60 HOUR),0),
(107,28,20,'这样会不会显得有点划水？',3,DATE_SUB(NOW(), INTERVAL 60 HOUR),0),
(108,28,3,'把经验传给新人比一直写代码更有价值，不算划水',20,DATE_SUB(NOW(), INTERVAL 60 HOUR),0),
(109,28,2,'考研优先，协会的事可以适当放手，老师这边理解',0,DATE_SUB(NOW(), INTERVAL 60 HOUR),0),
(110,29,11,'分词用的哪个库？停用词表哪来的？',0,DATE_SUB(NOW(), INTERVAL 70 HOUR),0),
(111,29,17,'jieba 分词，停用词用的开源表再手动补了几个',11,DATE_SUB(NOW(), INTERVAL 70 HOUR),0),
(112,29,6,'词频统计注意去掉「课程」「老师」这种高频无意义词',0,DATE_SUB(NOW(), INTERVAL 70 HOUR),0),
(113,30,5,'如果只做跨平台界面，Flutter 上手快；想理解安卓体系还是原生',0,DATE_SUB(NOW(), INTERVAL 80 HOUR),0),
(114,30,18,'那就业市场上原生需求会不会更多？',5,DATE_SUB(NOW(), INTERVAL 80 HOUR),0),
(115,30,5,'校园小应用两个都能做，先把一套 Widget / 布局思路搞懂',18,DATE_SUB(NOW(), INTERVAL 80 HOUR),0),
(116,30,10,'我前端出身，觉得 Flutter 的 Dart 语法挺友好',0,DATE_SUB(NOW(), INTERVAL 80 HOUR),0),
(117,31,15,'二分边界那块总写错，有固定模板吗？',0,DATE_SUB(NOW(), INTERVAL 90 HOUR),0),
(118,31,6,'有，课后我把两套边界模板发群里，照着套两遍',15,DATE_SUB(NOW(), INTERVAL 90 HOUR),0),
(119,31,11,'滑动窗口是不是也算双指针的一种？',0,DATE_SUB(NOW(), INTERVAL 90 HOUR),0),
(120,32,5,'断点是按设备宽度还是按内容宽度调的？',0,DATE_SUB(NOW(), INTERVAL 100 HOUR),0),
(121,32,10,'按内容，先排窄屏再往上加',5,DATE_SUB(NOW(), INTERVAL 100 HOUR),0),
(122,32,19,'表单校验可以加一些错误提示的文案规范',0,DATE_SUB(NOW(), INTERVAL 100 HOUR),0),
(123,33,4,'复盘模板有统一格式吗？',0,DATE_SUB(NOW(), INTERVAL 110 HOUR),0),
(124,33,1,'稍后发到群文件，按模块列即可',4,DATE_SUB(NOW(), INTERVAL 110 HOUR),0),
(125,33,8,'周末值班可以帮忙代班吗？',0,DATE_SUB(NOW(), INTERVAL 110 HOUR),0),
(126,34,4,'别照着敲，先看需求自己写，卡住了再回去对照',0,DATE_SUB(NOW(), INTERVAL 120 HOUR),0),
(127,34,7,'可是完全不看根本写不出来…',4,DATE_SUB(NOW(), INTERVAL 120 HOUR),0),
(128,34,4,'先写能跑的丑版本，再和教程对比差在哪，进步更快',7,DATE_SUB(NOW(), INTERVAL 120 HOUR),0),
(129,34,2,'合上书写一遍，记不住的地方就是要补的知识点',0,DATE_SUB(NOW(), INTERVAL 120 HOUR),0),
(130,35,9,'循环里的 i、j 算不算不合规？',0,DATE_SUB(NOW(), INTERVAL 130 HOUR),0),
(131,35,3,'短作用域的计数器用 i 没问题，别拿去命名业务变量',9,DATE_SUB(NOW(), INTERVAL 130 HOUR),0),
(132,35,4,'赞同，命名一致性比单个名字优美更重要',0,DATE_SUB(NOW(), INTERVAL 130 HOUR),0),
(133,36,14,'设计同学在赛前主要出哪些稿？',0,DATE_SUB(NOW(), INTERVAL 140 HOUR),0),
(134,36,19,'先出主流程的线框和关键页面配色，视觉细节赛后再磨',14,DATE_SUB(NOW(), INTERVAL 140 HOUR),0),
(135,36,3,'砍需求这一步很多队做不到，容易贪多',0,DATE_SUB(NOW(), INTERVAL 140 HOUR),0),
(136,37,17,'有配套的实验指导书吗？',0,DATE_SUB(NOW(), INTERVAL 150 HOUR),0),
(137,37,2,'MOOC 上的实验讲义够用，协会也有历年作业流转',17,DATE_SUB(NOW(), INTERVAL 150 HOUR),0),
(138,37,11,'虚拟内存那章建议先看图示再读文字',0,DATE_SUB(NOW(), INTERVAL 150 HOUR),0),
(139,38,19,'产品侧建议先按主题建目录，工具反而是其次',0,DATE_SUB(NOW(), INTERVAL 165 HOUR),0),
(140,38,10,'我用本地 Markdown + 图床，版本能自己管',0,DATE_SUB(NOW(), INTERVAL 165 HOUR),0),
(141,38,12,'Markdown 迁移方便，但手机端查看不太方便',10,DATE_SUB(NOW(), INTERVAL 165 HOUR),0),
(142,38,8,'同求，目前全靠收藏夹',0,DATE_SUB(NOW(), INTERVAL 165 HOUR),0),
(143,39,7,'${} 拼排序字段具体怎么白名单？',0,DATE_SUB(NOW(), INTERVAL 180 HOUR),0),
(144,39,4,'后端枚举里限定允许的列名，不在列表里就用默认值',7,DATE_SUB(NOW(), INTERVAL 180 HOUR),0),
(145,39,9,'这条应该写进新人代码规范',0,DATE_SUB(NOW(), INTERVAL 180 HOUR),0),
(146,40,3,'新人先从文档、注释、简单页面和小 bug 开始，不会一上来扛核心模块',0,DATE_SUB(NOW(), INTERVAL 195 HOUR),0),
(147,40,8,'那如果任务做不完怎么办？',3,DATE_SUB(NOW(), INTERVAL 195 HOUR),0),
(148,40,3,'及时在群里说，带教学长会拆小一点，卡住不说才容易拖进度',8,DATE_SUB(NOW(), INTERVAL 195 HOUR),0),
(149,40,16,'同零基础，我们可以一起从文档任务做起',0,DATE_SUB(NOW(), INTERVAL 195 HOUR),0),
(150,41,4,'备份脚本注意排除本地日志，别把包越滚越大',0,DATE_SUB(NOW(), INTERVAL 210 HOUR),0),
(151,41,13,'对，已经在打包前清了一次旧备份',4,DATE_SUB(NOW(), INTERVAL 210 HOUR),0),
(152,41,1,'这个可以推广到协会其他小项目',0,DATE_SUB(NOW(), INTERVAL 210 HOUR),0),
(153,42,6,'Kruskal 里的并查集要不要单独补？',0,DATE_SUB(NOW(), INTERVAL 225 HOUR),0),
(154,42,11,'要，先会合并与查询，再理解按边排序选最小',6,DATE_SUB(NOW(), INTERVAL 225 HOUR),0),
(155,42,17,'数据分析偶尔也要建图，这份顺序能用得上',0,DATE_SUB(NOW(), INTERVAL 225 HOUR),0),
(156,43,10,'那高度自适应的展开动画怎么办？',0,DATE_SUB(NOW(), INTERVAL 240 HOUR),0),
(157,43,5,'可以用 grid-template-rows 从 0 到 1fr，或者先测好高度',10,DATE_SUB(NOW(), INTERVAL 240 HOUR),0),
(158,43,14,'动画时长别太长，200-300ms 最顺手',0,DATE_SUB(NOW(), INTERVAL 240 HOUR),0),
(159,44,19,'可以写对某个学长学姐的感谢吗？',0,DATE_SUB(NOW(), INTERVAL 255 HOUR),0),
(160,44,1,'当然可以，征得对方同意就行',19,DATE_SUB(NOW(), INTERVAL 255 HOUR),0),
(161,44,8,'先来占楼，晚点认真写一段',0,DATE_SUB(NOW(), INTERVAL 255 HOUR),0),
(162,45,9,'数据分析取数为主的话，先把 SQL 和 Python 数据处理打扎实',0,DATE_SUB(NOW(), INTERVAL 270 HOUR),0),
(163,45,17,'那 Java 学到能写简单接口就可以了？',9,DATE_SUB(NOW(), INTERVAL 270 HOUR),0),
(164,45,9,'够入门，想转后端开发再深入 Spring 与工程化',17,DATE_SUB(NOW(), INTERVAL 270 HOUR),0),
(165,45,11,'算法基础对做特征和建模也有帮助，别完全放下',0,DATE_SUB(NOW(), INTERVAL 270 HOUR),0);

/* ---------- 收藏（post_collects 与实际条数一致） ---------- */
INSERT INTO `tb_post_collect_record` (`record_id`,`post_id`,`user_id`,`create_time`) VALUES
(1,1,8,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(2,1,7,DATE_SUB(NOW(), INTERVAL 25 HOUR)),
(3,1,6,DATE_SUB(NOW(), INTERVAL 24 HOUR)),
(4,1,3,DATE_SUB(NOW(), INTERVAL 23 HOUR)),
(5,2,6,DATE_SUB(NOW(), INTERVAL 48 HOUR)),
(6,2,4,DATE_SUB(NOW(), INTERVAL 47 HOUR)),
(7,2,8,DATE_SUB(NOW(), INTERVAL 46 HOUR)),
(8,2,7,DATE_SUB(NOW(), INTERVAL 45 HOUR)),
(9,3,7,DATE_SUB(NOW(), INTERVAL 62 HOUR)),
(10,3,5,DATE_SUB(NOW(), INTERVAL 61 HOUR)),
(11,3,8,DATE_SUB(NOW(), INTERVAL 60 HOUR)),
(12,4,8,DATE_SUB(NOW(), INTERVAL 78 HOUR)),
(13,4,3,DATE_SUB(NOW(), INTERVAL 77 HOUR)),
(14,4,7,DATE_SUB(NOW(), INTERVAL 76 HOUR)),
(15,5,6,DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(16,5,8,DATE_SUB(NOW(), INTERVAL 99 HOUR)),
(17,5,7,DATE_SUB(NOW(), INTERVAL 98 HOUR)),
(18,6,3,DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(19,6,7,DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(20,6,4,DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(21,6,8,DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(22,6,5,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(23,7,8,DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(24,7,7,DATE_SUB(NOW(), INTERVAL 29 HOUR)),
(25,7,5,DATE_SUB(NOW(), INTERVAL 28 HOUR)),
(26,7,6,DATE_SUB(NOW(), INTERVAL 27 HOUR)),
(27,8,7,DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(28,8,3,DATE_SUB(NOW(), INTERVAL 51 HOUR)),
(29,8,2,DATE_SUB(NOW(), INTERVAL 50 HOUR)),
(30,9,8,DATE_SUB(NOW(), INTERVAL 68 HOUR)),
(31,9,7,DATE_SUB(NOW(), INTERVAL 67 HOUR)),
(32,9,5,DATE_SUB(NOW(), INTERVAL 66 HOUR)),
(33,10,4,DATE_SUB(NOW(), INTERVAL 88 HOUR)),
(34,10,8,DATE_SUB(NOW(), INTERVAL 87 HOUR)),
(35,11,7,DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(36,11,3,DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(37,11,8,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(38,11,6,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(39,11,5,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(40,11,4,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(41,12,7,DATE_SUB(NOW(), INTERVAL 32 HOUR)),
(42,12,8,DATE_SUB(NOW(), INTERVAL 31 HOUR)),
(43,12,3,DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(44,12,6,DATE_SUB(NOW(), INTERVAL 29 HOUR)),
(45,12,5,DATE_SUB(NOW(), INTERVAL 28 HOUR)),
(46,13,8,DATE_SUB(NOW(), INTERVAL 55 HOUR)),
(47,13,7,DATE_SUB(NOW(), INTERVAL 54 HOUR)),
(48,14,6,DATE_SUB(NOW(), INTERVAL 74 HOUR)),
(49,14,8,DATE_SUB(NOW(), INTERVAL 73 HOUR)),
(50,14,7,DATE_SUB(NOW(), INTERVAL 72 HOUR)),
(51,14,3,DATE_SUB(NOW(), INTERVAL 71 HOUR)),
(52,15,7,DATE_SUB(NOW(), INTERVAL 96 HOUR)),
(53,15,4,DATE_SUB(NOW(), INTERVAL 95 HOUR)),
(54,15,8,DATE_SUB(NOW(), INTERVAL 94 HOUR)),
(55,16,5,DATE_SUB(NOW(), INTERVAL 118 HOUR)),
(56,16,8,DATE_SUB(NOW(), INTERVAL 117 HOUR)),
(57,17,7,DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(58,17,8,DATE_SUB(NOW(), INTERVAL 149 HOUR)),
(59,17,6,DATE_SUB(NOW(), INTERVAL 148 HOUR)),
(60,17,3,DATE_SUB(NOW(), INTERVAL 147 HOUR)),
(61,17,5,DATE_SUB(NOW(), INTERVAL 146 HOUR)),
(62,18,8,DATE_SUB(NOW(), INTERVAL 220 HOUR)),
(63,18,7,DATE_SUB(NOW(), INTERVAL 219 HOUR)),
(64,18,5,DATE_SUB(NOW(), INTERVAL 218 HOUR)),
(65,19,4,DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(66,19,8,DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(67,19,7,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(68,19,5,DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(69,19,3,DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(70,19,6,DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(71,20,8,DATE_SUB(NOW(), INTERVAL 260 HOUR)),
(72,20,7,DATE_SUB(NOW(), INTERVAL 259 HOUR)),
(73,20,5,DATE_SUB(NOW(), INTERVAL 258 HOUR)),
(74,21,3,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(75,21,7,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(76,21,10,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(77,22,8,DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(78,22,16,DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(79,23,10,DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(80,23,5,DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(81,23,8,DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(82,23,16,DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(83,24,3,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(84,24,9,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(85,24,17,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(86,25,14,DATE_SUB(NOW(), INTERVAL 34 HOUR)),
(87,25,5,DATE_SUB(NOW(), INTERVAL 34 HOUR)),
(88,26,16,DATE_SUB(NOW(), INTERVAL 40 HOUR)),
(89,26,7,DATE_SUB(NOW(), INTERVAL 40 HOUR)),
(90,27,13,DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(91,27,9,DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(92,27,4,DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(93,28,20,DATE_SUB(NOW(), INTERVAL 60 HOUR)),
(94,28,8,DATE_SUB(NOW(), INTERVAL 60 HOUR)),
(95,29,17,DATE_SUB(NOW(), INTERVAL 70 HOUR)),
(96,29,11,DATE_SUB(NOW(), INTERVAL 70 HOUR)),
(97,30,18,DATE_SUB(NOW(), INTERVAL 80 HOUR)),
(98,30,5,DATE_SUB(NOW(), INTERVAL 80 HOUR)),
(99,31,6,DATE_SUB(NOW(), INTERVAL 90 HOUR)),
(100,31,11,DATE_SUB(NOW(), INTERVAL 90 HOUR)),
(101,31,7,DATE_SUB(NOW(), INTERVAL 90 HOUR)),
(102,32,10,DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(103,32,5,DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(104,33,1,DATE_SUB(NOW(), INTERVAL 110 HOUR)),
(105,33,4,DATE_SUB(NOW(), INTERVAL 110 HOUR)),
(106,34,7,DATE_SUB(NOW(), INTERVAL 120 HOUR)),
(107,34,16,DATE_SUB(NOW(), INTERVAL 120 HOUR)),
(108,35,3,DATE_SUB(NOW(), INTERVAL 130 HOUR)),
(109,35,9,DATE_SUB(NOW(), INTERVAL 130 HOUR)),
(110,36,19,DATE_SUB(NOW(), INTERVAL 140 HOUR)),
(111,36,14,DATE_SUB(NOW(), INTERVAL 140 HOUR)),
(112,37,2,DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(113,37,17,DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(114,37,11,DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(115,38,12,DATE_SUB(NOW(), INTERVAL 165 HOUR)),
(116,38,19,DATE_SUB(NOW(), INTERVAL 165 HOUR)),
(117,39,4,DATE_SUB(NOW(), INTERVAL 180 HOUR)),
(118,39,7,DATE_SUB(NOW(), INTERVAL 180 HOUR)),
(119,39,9,DATE_SUB(NOW(), INTERVAL 180 HOUR)),
(120,40,8,DATE_SUB(NOW(), INTERVAL 195 HOUR)),
(121,40,16,DATE_SUB(NOW(), INTERVAL 195 HOUR)),
(122,41,13,DATE_SUB(NOW(), INTERVAL 210 HOUR)),
(123,41,4,DATE_SUB(NOW(), INTERVAL 210 HOUR)),
(124,42,11,DATE_SUB(NOW(), INTERVAL 225 HOUR)),
(125,42,6,DATE_SUB(NOW(), INTERVAL 225 HOUR)),
(126,43,5,DATE_SUB(NOW(), INTERVAL 240 HOUR)),
(127,43,10,DATE_SUB(NOW(), INTERVAL 240 HOUR)),
(128,44,1,DATE_SUB(NOW(), INTERVAL 255 HOUR)),
(129,44,19,DATE_SUB(NOW(), INTERVAL 255 HOUR)),
(130,45,17,DATE_SUB(NOW(), INTERVAL 270 HOUR)),
(131,45,9,DATE_SUB(NOW(), INTERVAL 270 HOUR));

/* ---------- 点赞记录（post_like） ---------- */
INSERT INTO `tb_sw_blog_reaction` (`record_id`,`target_type`,`target_id`,`user_id`,`create_time`) VALUES
(31,'post_like',21,4,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(32,'post_like',21,3,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(33,'post_like',21,7,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(34,'post_like',21,15,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(35,'post_like',22,15,DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(36,'post_like',22,8,DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(37,'post_like',22,2,DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(38,'post_like',23,5,DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(39,'post_like',23,10,DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(40,'post_like',23,7,DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(41,'post_like',24,9,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(42,'post_like',24,3,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(43,'post_like',24,4,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(44,'post_like',24,17,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(45,'post_like',25,14,DATE_SUB(NOW(), INTERVAL 34 HOUR)),
(46,'post_like',25,10,DATE_SUB(NOW(), INTERVAL 34 HOUR)),
(47,'post_like',25,19,DATE_SUB(NOW(), INTERVAL 34 HOUR)),
(48,'post_like',26,16,DATE_SUB(NOW(), INTERVAL 40 HOUR)),
(49,'post_like',26,4,DATE_SUB(NOW(), INTERVAL 40 HOUR)),
(50,'post_like',26,7,DATE_SUB(NOW(), INTERVAL 40 HOUR)),
(51,'post_like',27,13,DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(52,'post_like',27,9,DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(53,'post_like',27,3,DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(54,'post_like',28,20,DATE_SUB(NOW(), INTERVAL 60 HOUR)),
(55,'post_like',28,3,DATE_SUB(NOW(), INTERVAL 60 HOUR)),
(56,'post_like',28,2,DATE_SUB(NOW(), INTERVAL 60 HOUR)),
(57,'post_like',29,17,DATE_SUB(NOW(), INTERVAL 70 HOUR)),
(58,'post_like',29,6,DATE_SUB(NOW(), INTERVAL 70 HOUR)),
(59,'post_like',29,11,DATE_SUB(NOW(), INTERVAL 70 HOUR)),
(60,'post_like',30,18,DATE_SUB(NOW(), INTERVAL 80 HOUR)),
(61,'post_like',30,5,DATE_SUB(NOW(), INTERVAL 80 HOUR)),
(62,'post_like',30,10,DATE_SUB(NOW(), INTERVAL 80 HOUR)),
(63,'post_like',31,6,DATE_SUB(NOW(), INTERVAL 90 HOUR)),
(64,'post_like',31,11,DATE_SUB(NOW(), INTERVAL 90 HOUR)),
(65,'post_like',31,7,DATE_SUB(NOW(), INTERVAL 90 HOUR)),
(66,'post_like',31,15,DATE_SUB(NOW(), INTERVAL 90 HOUR)),
(67,'post_like',32,10,DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(68,'post_like',32,5,DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(69,'post_like',32,19,DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(70,'post_like',33,1,DATE_SUB(NOW(), INTERVAL 110 HOUR)),
(71,'post_like',33,3,DATE_SUB(NOW(), INTERVAL 110 HOUR)),
(72,'post_like',34,7,DATE_SUB(NOW(), INTERVAL 120 HOUR)),
(73,'post_like',34,2,DATE_SUB(NOW(), INTERVAL 120 HOUR)),
(74,'post_like',34,4,DATE_SUB(NOW(), INTERVAL 120 HOUR)),
(75,'post_like',35,3,DATE_SUB(NOW(), INTERVAL 130 HOUR)),
(76,'post_like',35,9,DATE_SUB(NOW(), INTERVAL 130 HOUR)),
(77,'post_like',35,4,DATE_SUB(NOW(), INTERVAL 130 HOUR)),
(78,'post_like',36,19,DATE_SUB(NOW(), INTERVAL 140 HOUR)),
(79,'post_like',36,14,DATE_SUB(NOW(), INTERVAL 140 HOUR)),
(80,'post_like',36,3,DATE_SUB(NOW(), INTERVAL 140 HOUR)),
(81,'post_like',37,2,DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(82,'post_like',37,17,DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(83,'post_like',37,11,DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(84,'post_like',38,12,DATE_SUB(NOW(), INTERVAL 165 HOUR)),
(85,'post_like',38,19,DATE_SUB(NOW(), INTERVAL 165 HOUR)),
(86,'post_like',38,10,DATE_SUB(NOW(), INTERVAL 165 HOUR)),
(87,'post_like',39,4,DATE_SUB(NOW(), INTERVAL 180 HOUR)),
(88,'post_like',39,9,DATE_SUB(NOW(), INTERVAL 180 HOUR)),
(89,'post_like',39,7,DATE_SUB(NOW(), INTERVAL 180 HOUR)),
(90,'post_like',40,8,DATE_SUB(NOW(), INTERVAL 195 HOUR)),
(91,'post_like',40,15,DATE_SUB(NOW(), INTERVAL 195 HOUR)),
(92,'post_like',40,3,DATE_SUB(NOW(), INTERVAL 195 HOUR)),
(93,'post_like',41,13,DATE_SUB(NOW(), INTERVAL 210 HOUR)),
(94,'post_like',41,4,DATE_SUB(NOW(), INTERVAL 210 HOUR)),
(95,'post_like',41,1,DATE_SUB(NOW(), INTERVAL 210 HOUR)),
(96,'post_like',42,11,DATE_SUB(NOW(), INTERVAL 225 HOUR)),
(97,'post_like',42,6,DATE_SUB(NOW(), INTERVAL 225 HOUR)),
(98,'post_like',42,17,DATE_SUB(NOW(), INTERVAL 225 HOUR)),
(99,'post_like',43,5,DATE_SUB(NOW(), INTERVAL 240 HOUR)),
(100,'post_like',43,10,DATE_SUB(NOW(), INTERVAL 240 HOUR)),
(101,'post_like',44,1,DATE_SUB(NOW(), INTERVAL 255 HOUR)),
(102,'post_like',44,3,DATE_SUB(NOW(), INTERVAL 255 HOUR)),
(103,'post_like',45,17,DATE_SUB(NOW(), INTERVAL 270 HOUR)),
(104,'post_like',45,9,DATE_SUB(NOW(), INTERVAL 270 HOUR)),
(105,'post_like',45,11,DATE_SUB(NOW(), INTERVAL 270 HOUR));

/* ---------- v2.8.0 站内通知演示数据 ---------- */
INSERT INTO `tb_sw_blog_notification`
  (`notification_id`,`receiver_id`,`sender_id`,`type`,`post_id`,`comment_id`,`content`,`read_status`,`create_time`) VALUES
  (1,1,0,'post_approved',1,0,'你的文章《2026 秋季软件协会招新补录通知》已审核通过',0,DATE_SUB(NOW(), INTERVAL 30 HOUR)),
  (2,1,15,'post_reply',21,84,'评论了你的帖子：loading 状态一般写多久合适？',0,DATE_SUB(NOW(), INTERVAL 9 HOUR)),
  (3,1,7,'comment_reply',21,82,'回复了你的评论：我们项目也遇到过，点一下冒两条',0,DATE_SUB(NOW(), INTERVAL 4 HOUR));
