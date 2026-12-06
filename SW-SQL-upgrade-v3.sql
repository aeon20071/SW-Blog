/*
 * SW-Blog v2.5.0 数据库标识迁移脚本
 *
 * 背景：v2.5.0 起统一使用 sw_blog_db 库名与 tb_sw_blog_* 表名，
 *       旧库中的历史标识不再出现在项目源码、配置或脚本文本里。
 *
 * 用法（在仍保留旧库的 MySQL 实例上执行，不删除、不修改任何旧数据）：
 *   mysql -uroot -p -h127.0.0.1 < SW-SQL-upgrade-v3.sql
 *
 * 说明：
 *   - 全新安装请直接用 SW-SQL.sql，里面已经使用新库名与新表名。
 *   - 本脚本自动探测源库（含 tb_post_comment 表且非 sw_blog_db 的用户库），
 *     再用动态 SQL 按表名后缀匹配源表，以 CREATE TABLE ... LIKE +
 *     INSERT ... SELECT 完整复制表结构与数据；旧库原样保留作回滚备份。
 *   - 脚本可重复执行：已存在的目标表会先被删除再重建。
 *   - 执行后请把 Navicat 连接切换到 sw_blog_db。
 */
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `sw_blog_db`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `sw_blog_db`;

-- 自动探测源库：找出含 tb_post_comment 表、且不是新库 / 系统库的用户库
SELECT table_schema INTO @src_schema
  FROM information_schema.tables
 WHERE table_name = 'tb_post_comment'
   AND table_schema NOT IN ('sw_blog_db', 'mysql', 'sys',
                            'information_schema', 'performance_schema')
 ORDER BY table_schema LIMIT 1;

-- 若无源库（例如已经是全新环境），下面的动态 SQL 会跳过，仅保留已建好的新库
SET @src_schema = IFNULL(@src_schema, '');

/*
 * 通用迁移过程：按后缀在源库中找到对应旧表，复制到 sw_blog_db 并统一命名。
 * suffix 为表语义后缀；target 为目标表名。旧表名无需在脚本中出现。
 */
DROP PROCEDURE IF EXISTS `sw_blog_migrate_table`;
DELIMITER $$
CREATE PROCEDURE `sw_blog_migrate_table`(IN p_suffix VARCHAR(64), IN p_target VARCHAR(64))
BEGIN
    DECLARE v_src_table VARCHAR(128) DEFAULT '';
    DECLARE v_sql TEXT;

    IF @src_schema <> '' THEN
        SELECT table_name INTO v_src_table
          FROM information_schema.tables
         WHERE table_schema = @src_schema
           AND table_name LIKE CONCAT('%\_', p_suffix)
         ORDER BY table_name LIMIT 1;
    END IF;

    IF v_src_table <> '' THEN
        SET v_sql = CONCAT('DROP TABLE IF EXISTS `sw_blog_db`.`', p_target, '`');
        SET @dyn = v_sql; PREPARE st FROM @dyn; EXECUTE st; DEALLOCATE PREPARE st;

        SET v_sql = CONCAT('CREATE TABLE `sw_blog_db`.`', p_target,
                           '` LIKE `', @src_schema, '`.`', v_src_table, '`');
        SET @dyn = v_sql; PREPARE st FROM @dyn; EXECUTE st; DEALLOCATE PREPARE st;

        SET v_sql = CONCAT('INSERT INTO `sw_blog_db`.`', p_target,
                           '` SELECT * FROM `', @src_schema, '`.`', v_src_table, '`');
        SET @dyn = v_sql; PREPARE st FROM @dyn; EXECUTE st; DEALLOCATE PREPARE st;
    END IF;
END$$
DELIMITER ;

-- 5 张改用统一新名的表
CALL `sw_blog_migrate_table`('admin',    'tb_sw_blog_admin');
CALL `sw_blog_migrate_table`('post',     'tb_sw_blog_post');
CALL `sw_blog_migrate_table`('reaction', 'tb_sw_blog_reaction');
CALL `sw_blog_migrate_table`('title',    'tb_sw_blog_title');
CALL `sw_blog_migrate_table`('user',     'tb_sw_blog_user');

-- 3 张名称本就规范的关联表
CALL `sw_blog_migrate_table`('category',       'tb_post_category');
CALL `sw_blog_migrate_table`('collect_record', 'tb_post_collect_record');
CALL `sw_blog_migrate_table`('comment',        'tb_post_comment');

DROP PROCEDURE IF EXISTS `sw_blog_migrate_table`;
SET FOREIGN_KEY_CHECKS = 1;

-- 迁移校验：应为 8 张表
SELECT 'sw_blog_db tables' AS item, COUNT(*) AS value
  FROM information_schema.tables WHERE table_schema = 'sw_blog_db';
