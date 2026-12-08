/*
 * SW-Blog v3.1.0 P0 安全修复升级脚本
 *
 * 目标：
 *   1) password_md5 由 varchar(32) 扩到 varchar(128)，容纳 PBKDF2WithHmacSHA256
 *      摘要（格式 pbkdf2$迭代次数$盐$摘要）；旧 32 位 MD5 保持可用，登录后透明升级。
 *   2) 账号表新增 deleted 软删除标记，删除会员不再物理删除，帖子/评论/收藏保留。
 *
 * 用法（对已有 sw_blog_db 执行，可重复运行）：
 *   mysql -uroot -p -h127.0.0.1 < SW-SQL-upgrade-v6.sql
 *
 * 前置：先执行 SW-SQL-upgrade-v5.sql；全新安装直接用 SW-SQL.sql（已内置新结构）。
 */
SET NAMES utf8mb4;
USE `sw_blog_db`;

-- 1) 扩容密码摘要列（幂等，重复执行只是再次 MODIFY 为相同定义）
ALTER TABLE `tb_sw_blog_user`
  MODIFY COLUMN `password_md5` varchar(128) CHARACTER SET utf8 NOT NULL DEFAULT ''
  COMMENT '密码摘要：旧32位MD5兼容，新PBKDF2带随机盐';

-- 2) 增加软删除列（仅缺失时执行）
SET @v6_deleted_exists = (SELECT COUNT(*) FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA` = 'sw_blog_db' AND `TABLE_NAME` = 'tb_sw_blog_user' AND `COLUMN_NAME` = 'deleted');
SET @v6_sql = IF(@v6_deleted_exists = 0,
  'ALTER TABLE `tb_sw_blog_user` ADD COLUMN `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT ''软删除标记 0=正常 1=已删除（保留关联数据）'' AFTER `user_role`',
  'SELECT ''v6 deleted column already exists'' AS info');
PREPARE v6_stmt FROM @v6_sql; EXECUTE v6_stmt; DEALLOCATE PREPARE v6_stmt;

UPDATE `tb_sw_blog_user` SET `deleted` = 0 WHERE `deleted` IS NULL;

-- 3) 迁移标记
INSERT INTO `tb_sw_blog_schema_meta` (`meta_key`, `meta_value`, `updated_time`)
  VALUES ('security_v6_migrated', 'v3.1.0', NOW())
  ON DUPLICATE KEY UPDATE `meta_value` = 'v3.1.0', `updated_time` = NOW();

-- 校验：列类型应为 varchar(128)，deleted 列存在且默认 0
SELECT `COLUMN_NAME`, `COLUMN_TYPE`, `COLUMN_DEFAULT`
  FROM `information_schema`.`COLUMNS`
  WHERE `TABLE_SCHEMA` = 'sw_blog_db' AND `TABLE_NAME` = 'tb_sw_blog_user'
    AND `COLUMN_NAME` IN ('password_md5', 'deleted');
SELECT COUNT(*) AS active_users FROM `tb_sw_blog_user` WHERE `deleted` = 0;
