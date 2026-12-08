package com.sw.blog;

import com.sw.blog.service.SWBlogBackupService;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** v3.6.0 P0 恢复脚本安全校验与切分测试 */
class BackupSafetyTest {

    @Test
    void rejectsDangerousStatements() {
        String[] bad = {
                "DROP DATABASE sw_blog_db;",
                "TRUNCATE TABLE tb_sw_blog_user;",
                "ALTER TABLE tb_sw_blog_user ADD x int;",
                "GRANT ALL ON *.* TO 'x'@'%';",
                "SELECT 1 INTO OUTFILE '/tmp/x';",
                "RENAME TABLE a TO b;",
                "DROP TABLE tb_sw_blog_user;",
                "DELETE FROM tb_sw_blog_user;",
                "SET GLOBAL max_connections = 100;"
        };
        for (String sql : bad) {
            assertThrows(IllegalArgumentException.class, () -> SWBlogBackupService.validateSqlSafety(sql), sql);
        }
    }

    @Test
    void allowsBackupScriptPattern() {
        assertDoesNotThrow(() -> SWBlogBackupService.validateSqlSafety(
                "DROP TABLE IF EXISTS `tb_sw_blog_post`; "
                        + "CREATE TABLE `tb_sw_blog_post` (id bigint); "
                        + "INSERT INTO `tb_sw_blog_post` (`id`) VALUES (1);"));
    }

    @Test
    void ignoresSqlComments() {
        assertDoesNotThrow(() -> SWBlogBackupService.validateSqlSafety(
                "-- DROP DATABASE evil;\n/* TRUNCATE TABLE x; */\nSELECT 1;"));
    }

    @Test
    void splitsSemicolonsInsideQuotes() {
        List<String> parts = SWBlogBackupService.splitSql(
                "INSERT INTO t (a) VALUES ('x;y'); SELECT 2; -- note\n");
        assertEquals(Arrays.asList("INSERT INTO t (a) VALUES ('x;y')", "SELECT 2"), parts);
    }

    @Test
    void rejectsEscapedQuoteTrick() {
        assertDoesNotThrow(() -> SWBlogBackupService.validateSqlSafety(
                "INSERT INTO t (a) VALUES ('a\\';b');"));
    }
}
