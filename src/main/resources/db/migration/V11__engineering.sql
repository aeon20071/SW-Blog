-- Flyway V11 · v3.8.0 工程化基线标记
-- 已有库在 baseline-version=10 处接管，本迁移负责登记工程化版本；
-- 新库执行 V1 全量脚本后同样登记，保证两条路径的 schema_meta 一致。
INSERT INTO `tb_sw_blog_schema_meta` (`meta_key`, `meta_value`)
VALUES ('engineering_v11_migrated', 'v3.8.0')
ON DUPLICATE KEY UPDATE `meta_value` = VALUES(`meta_value`), `updated_time` = CURRENT_TIMESTAMP;
