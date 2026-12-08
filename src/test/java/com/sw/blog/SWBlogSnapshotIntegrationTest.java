package com.sw.blog;

import com.sw.blog.service.SWBlogBackupService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/** v3.6.0 P0 快照创建 / 列表 / 删除 / 恢复保护测试 */
@SpringBootTest
class SWBlogSnapshotIntegrationTest {

    @Autowired
    SWBlogBackupService backupService;

    @AfterEach
    void cleanup() {
        for (com.sw.blog.entity.SWBlogSnapshot s : backupService.listSnapshots()) {
            backupService.deleteSnapshot(s.getFileName());
        }
    }

    @Test
    void createsListsAndDeletesSnapshot() {
        assertTrue(backupService.listSnapshots().isEmpty());
        String name = backupService.createSnapshot("manual");
        assertTrue(name.matches("snapshot_\\d{8}_\\d{6}_\\d{3}_manual\\.sql"), name);
        assertTrue(backupService.listSnapshots().stream()
                .anyMatch(s -> name.equals(s.getFileName()) && "manual".equals(s.getReason())));
        assertTrue(backupService.deleteSnapshot(name));
        assertFalse(backupService.listSnapshots().stream().anyMatch(s -> name.equals(s.getFileName())));
    }

    @Test
    void dangerousSqlIsRejectedBeforeSnapshot() {
        int before = backupService.listSnapshots().size();
        assertThrows(IllegalArgumentException.class, () -> backupService.restore("DROP DATABASE sw_blog_db;"));
        assertEquals(before, backupService.listSnapshots().size());
    }

    /** v3.8.0：危险语句在快照之前被拦截，且不会留下任何快照。 */
    @ParameterizedTest(name = "恢复前拒绝且不留快照: {0}")
    @ValueSource(strings = {
            "DROP DATABASE sw_blog_db;",
            "TRUNCATE TABLE tb_sw_blog_user;",
            "DELETE FROM tb_sw_blog_user;",
            "SET GLOBAL max_connections = 100;",
            "SELECT 1 INTO OUTFILE '/tmp/x';"
    })
    void dangerousSqlNeverCreatesSnapshot(String sql) {
        int before = backupService.listSnapshots().size();
        assertThrows(IllegalArgumentException.class, () -> backupService.restore(sql), sql);
        assertEquals(before, backupService.listSnapshots().size(), sql);
    }

    @Test
    void harmlessRestoreCreatesRestoreSnapshot() {
        int executed = backupService.restore("SELECT 1;");
        assertEquals(1, executed);
        assertTrue(backupService.listSnapshots().stream()
                .anyMatch(s -> "restore".equals(s.getReason())));
    }

    @Test
    void rejectsPathTraversalSnapshotName() {
        assertThrows(IllegalArgumentException.class, () -> backupService.restoreSnapshot("../evil.sql"));
        assertThrows(IllegalArgumentException.class, () -> backupService.deleteSnapshot("../../x.sql"));
    }
}
