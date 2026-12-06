/*
 * SW-Blog v2.0.0 增量迁移脚本（对已有数据库执行，不删任何原有数据）
 * 用法：mysql -uroot -p -h127.0.0.1 my_bbs_db < SW-SQL-upgrade-v2.sql
 * 说明：全新安装请直接用 SW-SQL.sql，里面已包含下面的建表语句。
 */
SET NAMES utf8mb4;
USE `my_bbs_db`;

CREATE TABLE IF NOT EXISTS `tb_bbs_reaction` (
  `record_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `target_type` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'post_like / post_share / comment_like',
  `target_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '帖子或评论id',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '操作用户id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `uk_reaction` (`target_type`,`target_id`,`user_id`),
  KEY `idx_reaction_target` (`target_type`,`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

/* 演示数据：让详情页一打开就有可交互的点赞/分享计数（INSERT IGNORE 保证可重复执行） */
INSERT IGNORE INTO `tb_bbs_reaction` (`target_type`,`target_id`,`user_id`) VALUES
('post_like',1,2),('post_like',1,3),('post_like',1,4),('post_like',1,5),
('post_like',2,3),('post_like',2,6),('post_like',2,7),
('post_like',3,2),('post_like',3,5),('post_like',3,8),
('post_like',4,4),('post_like',4,6),('post_like',5,2),('post_like',6,7),
('post_share',1,3),('post_share',1,6),('post_share',2,4),('post_share',3,8),
('comment_like',1,2),('comment_like',1,3),('comment_like',2,4),
('comment_like',3,5),('comment_like',4,2),('comment_like',5,6),
('comment_like',6,3),('comment_like',7,7),('comment_like',8,4);
