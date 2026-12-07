/*
 * SW-Blog v2.9.0 统一账号体系升级脚本
 *
 * 背景：前后台账号合并。废弃独立管理员表 tb_sw_blog_admin，
 *       tb_sw_blog_user 新增 user_role（0=普通会员 1=管理员），
 *       全站只用前台 /login 登录，仅管理员可进入后台。
 *
 * 用法（对已有 sw_blog_db 库执行，可重复运行）：
 *   mysql -uroot -p -h127.0.0.1 < SW-SQL-upgrade-v4.sql
 *
 * 说明：
 *   - 全新安装请直接用 SW-SQL.sql（已内置 user_role 与管理员授权）。
 *   - 官方账号 swa@swa.edu.cn（user_id=1）授予管理员角色。
 *   - 旧管理员表里如有邮箱形式的账号且已存在于会员表，一并授予管理员。
 *   - 迁移完成后删除 tb_sw_blog_admin。
 */
SET NAMES utf8mb4;
USE `sw_blog_db`;

-- 1) 幂等加列：user_role
SET @has_col = (SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema = 'sw_blog_db'
                   AND table_name = 'tb_sw_blog_user'
                   AND column_name = 'user_role');
SET @sql = IF(@has_col = 0,
  'ALTER TABLE `tb_sw_blog_user` ADD COLUMN `user_role` tinyint(1) NOT NULL DEFAULT 0 COMMENT ''账号角色 0=普通会员 1=管理员(可登录后台)'' AFTER `user_status`',
  'SELECT ''user_role already exists'' AS info');
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;

-- 2) 官方账号授予管理员
UPDATE `tb_sw_blog_user` SET `user_role` = 1 WHERE `login_name` = 'swa@swa.edu.cn';

-- 3) 旧管理员表中的邮箱账号如与会员重合，一并授予管理员
SET @has_admin = (SELECT COUNT(*) FROM information_schema.tables
                   WHERE table_schema = 'sw_blog_db' AND table_name = 'tb_sw_blog_admin');
SET @sql = IF(@has_admin > 0,
  'UPDATE `tb_sw_blog_user` u JOIN `tb_sw_blog_admin` a ON u.login_name = a.aname SET u.user_role = 1',
  'SELECT ''tb_sw_blog_admin not present'' AS info');
PREPARE st FROM @sql; EXECUTE st; DEALLOCATE PREPARE st;

-- 4) 删除独立管理员表
DROP TABLE IF EXISTS `tb_sw_blog_admin`;

-- 迁移校验：管理员名单（应至少含 swa@swa.edu.cn）
SELECT user_id, login_name, nick_name, user_role
  FROM tb_sw_blog_user WHERE user_role = 1;
