/*
 * SW-Blog v3.0.0 账号权限分级升级脚本
 *
 * 目标：把 v2.9.0 的「会员 0 / 管理员 1」两级模型升级为五级账号：
 *       0=会员 1=认证作者 2=编辑 3=管理员 4=站长（未登录游客构成第六级访问层）。
 *
 * 用法（对已有 sw_blog_db 执行，可重复运行）：
 *   mysql -uroot -p -h127.0.0.1 < SW-SQL-upgrade-v5.sql
 *
 * 说明：
 *   - 全新安装请直接用 SW-SQL.sql，里面已内置新的角色值和审计表。
 *   - 旧管理员（user_role=1 且邮箱 swa@swa.edu.cn）先映射为管理员 3，再授予站长 4。
 *   - 演示账号按职责预置：老师=编辑、会长=管理员、技术部=认证作者，其余为会员。
 *   - 已有手动调整过的角色会被脚本覆盖为上述演示值；如需保留自定义角色，
 *     请在执行前备份，或执行后重新用后台「会员管理」分配。
 */
SET NAMES utf8mb4;
USE `sw_blog_db`;

-- 1) 审计日志表（敏感操作留痕）
CREATE TABLE IF NOT EXISTS `tb_sw_blog_audit_log` (
  `log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '审计主键',
  `operator_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '操作人id，0 为系统',
  `operator_name` varchar(32) NOT NULL DEFAULT '' COMMENT '操作人昵称快照',
  `action` varchar(64) NOT NULL DEFAULT '' COMMENT '动作：post_approve / user_mute / role_change 等',
  `target_type` varchar(32) NOT NULL DEFAULT '' COMMENT '对象类型：post / user / category',
  `target_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '对象id',
  `detail` varchar(255) NOT NULL DEFAULT '' COMMENT '操作详情',
  `ip` varchar(64) NOT NULL DEFAULT '' COMMENT '操作来源 IP',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`log_id`),
  KEY `idx_audit_time` (`create_time`),
  KEY `idx_audit_operator` (`operator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2) 迁移标记表：保证角色映射只跑一次
CREATE TABLE IF NOT EXISTS `tb_sw_blog_schema_meta` (
  `meta_key` varchar(64) NOT NULL COMMENT '迁移标记键',
  `meta_value` varchar(64) NOT NULL DEFAULT '' COMMENT '标记值',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`meta_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3) 更新字段注释（值本身不变，旧 0/1 仍是合法的新角色值）
ALTER TABLE `tb_sw_blog_user`
  MODIFY COLUMN `user_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '用户状态 0=正常 1=禁言 2=封禁',
  MODIFY COLUMN `user_role` tinyint(1) NOT NULL DEFAULT 0 COMMENT '账号角色 0=会员 1=认证作者 2=编辑 3=管理员 4=站长';

-- 4) 旧管理员 1 → 管理员 3（只认官方账号，避免把新版的认证作者误升级）
SET @v5_done = (SELECT COUNT(*) FROM `tb_sw_blog_schema_meta` WHERE `meta_key` = 'role_v5_migrated');
SET @sql = IF(@v5_done = 0,
  'UPDATE `tb_sw_blog_user` SET `user_role` = 3 WHERE `user_role` = 1 AND `login_name` = ''swa@swa.edu.cn''',
  'SELECT ''v5 role mapping already applied'' AS info');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 5) 演示账号分级（幂等）
UPDATE `tb_sw_blog_user` SET `user_role` = 4 WHERE `login_name` = 'swa@swa.edu.cn';
UPDATE `tb_sw_blog_user` SET `user_role` = 3 WHERE `login_name` = 'president@swa.edu.cn';
UPDATE `tb_sw_blog_user` SET `user_role` = 2 WHERE `login_name` = 'teacher@swa.edu.cn';
UPDATE `tb_sw_blog_user` SET `user_role` = 1 WHERE `login_name` = 'zhou@swa.edu.cn';

INSERT INTO `tb_sw_blog_schema_meta` (`meta_key`, `meta_value`, `updated_time`)
  VALUES ('role_v5_migrated', 'v3.0.0', NOW())
  ON DUPLICATE KEY UPDATE `meta_value` = 'v3.0.0', `updated_time` = NOW();

-- 迁移校验：应看到站长 1 人、管理员 1 人、编辑 1 人、认证作者 1 人
SELECT user_id, login_name, nick_name, user_role FROM `tb_sw_blog_user`
  WHERE `user_role` > 0 ORDER BY `user_role` DESC, `user_id`;
