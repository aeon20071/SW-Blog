package com.sw.blog;

import com.sw.blog.service.SWBlogBackupService;
import com.sw.blog.service.SWBlogBackupSqlGuard;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** v3.8.0 工程化：恢复脚本安全规则与切分逻辑的参数化覆盖。 */
class SWBlogBackupRestoreParameterizedTest {

    @ParameterizedTest(name = "拒绝危险语句: {0}")
    @ValueSource(strings = {
            "DROP DATABASE sw_blog_db;",
            "drop   database `x`;",
            "TRUNCATE TABLE tb_sw_blog_user;",
            "ALTER TABLE tb_sw_blog_user ADD x int;",
            "GRANT ALL ON *.* TO 'x'@'%';",
            "REVOKE ALL ON *.* FROM 'x'@'%';",
            "SET GLOBAL max_connections = 100;",
            "SET @@global.sql_mode = '';",
            "SELECT 1 INTO OUTFILE '/tmp/x';",
            "SELECT LOAD_FILE('/etc/passwd');",
            "RENAME TABLE a TO b;",
            "DROP TABLE tb_sw_blog_user;",
            "DELETE FROM tb_sw_blog_user;",
            "CREATE TRIGGER x AFTER INSERT ON t FOR EACH ROW BEGIN END;",
            "DROP VIEW v;",
            "CREATE USER 'x'@'%';",
            "SET PASSWORD = 'x';"
    })
    void rejectsDangerousSql(String sql) {
        assertThrows(IllegalArgumentException.class, () -> SWBlogBackupSqlGuard.validate(sql), sql);
        assertThrows(IllegalArgumentException.class, () -> SWBlogBackupService.validateSqlSafety(sql), sql);
    }

    @ParameterizedTest(name = "注释伪装仍被拒绝: {0}")
    @ValueSource(strings = {
            "-- 正常说明\nDROP DATABASE sw_blog_db;",
            "/* 正常说明 */ TRUNCATE TABLE t;",
            "/* 多行\n注释 */\nDELETE FROM t;"
    })
    void rejectsDangerousSqlInsideComments(String sql) {
        assertThrows(IllegalArgumentException.class, () -> SWBlogBackupSqlGuard.validate(sql), sql);
    }

    @ParameterizedTest(name = "放行安全语句: {0}")
    @ValueSource(strings = {
            "SELECT 1;",
            "DROP TABLE IF EXISTS `tb_sw_blog_post`;",
            "INSERT INTO `tb_sw_blog_post` (`post_id`) VALUES (1);",
            "UPDATE tb_sw_blog_post SET post_title = 'a' WHERE post_id = 1;",
            "DELETE FROM tb_sw_blog_post WHERE post_id = 1;",
            "-- DROP DATABASE evil;\n/* TRUNCATE TABLE x; */ SELECT 1;"
    })
    void allowsSafeSql(String sql) {
        assertDoesNotThrow(() -> SWBlogBackupSqlGuard.validate(sql), sql);
        assertDoesNotThrow(() -> SWBlogBackupService.validateSqlSafety(sql), sql);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\n\t"})
    void rejectsBlankSql(String sql) {
        assertThrows(IllegalArgumentException.class, () -> SWBlogBackupSqlGuard.validate(sql));
    }

    @ParameterizedTest(name = "切分 {0} -> {1} 条")
    @CsvSource({
            "'SELECT 1; SELECT 2;', 2",
            "'INSERT INTO t (a) VALUES (''x;y''); SELECT 2;', 2",
            "'UPDATE t SET a = \"b;c\" WHERE id = 1;', 1",
            "'-- 注释;带分号\nSELECT 1;', 1",
            "'', 0"
    })
    void splitsStatements(String sql, int expected) {
        List<String> parts = SWBlogBackupSqlGuard.split(sql);
        assertEquals(expected, parts.size(), parts.toString());
    }
}
