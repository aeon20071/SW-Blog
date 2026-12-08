package com.sw.blog;

import com.sw.blog.common.SWBlogPermission;
import com.sw.blog.common.SWBlogRole;
import com.sw.blog.common.SWBlogRolePermissions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/** v3.8.0 工程化：角色 × 权限点全矩阵参数化覆盖。 */
class SWBlogPermissionMatrixTest {

    private static final Map<String, SWBlogRole> MIN_ROLE = new LinkedHashMap<>();

    static {
        MIN_ROLE.put(SWBlogPermission.BACKEND_ACCESS, SWBlogRole.EDITOR);
        MIN_ROLE.put(SWBlogPermission.POST_PUBLISH_DIRECT, SWBlogRole.AUTHOR);
        MIN_ROLE.put(SWBlogPermission.POST_EDIT_ANY, SWBlogRole.EDITOR);
        MIN_ROLE.put(SWBlogPermission.POST_REVIEW, SWBlogRole.EDITOR);
        MIN_ROLE.put(SWBlogPermission.NOTICE_MANAGE, SWBlogRole.EDITOR);
        MIN_ROLE.put(SWBlogPermission.MEDIA_MANAGE, SWBlogRole.EDITOR);
        MIN_ROLE.put(SWBlogPermission.USER_MANAGE, SWBlogRole.ADMIN);
        MIN_ROLE.put(SWBlogPermission.ROLE_ASSIGN, SWBlogRole.ADMIN);
        MIN_ROLE.put(SWBlogPermission.AUDIT_VIEW, SWBlogRole.ADMIN);
        MIN_ROLE.put(SWBlogPermission.ANALYTICS_VIEW, SWBlogRole.ADMIN);
        MIN_ROLE.put(SWBlogPermission.ROLE_ASSIGN_STAFF, SWBlogRole.WEBMASTER);
        MIN_ROLE.put(SWBlogPermission.SITE_SETTINGS, SWBlogRole.WEBMASTER);
        MIN_ROLE.put(SWBlogPermission.DATA_BACKUP, SWBlogRole.WEBMASTER);
        MIN_ROLE.put(SWBlogPermission.MODERATION_MANAGE, SWBlogRole.WEBMASTER);
    }

    static Stream<Arguments> matrix() {
        List<Arguments> cases = new ArrayList<>();
        for (SWBlogRole role : SWBlogRole.values()) {
            for (Map.Entry<String, SWBlogRole> entry : MIN_ROLE.entrySet()) {
                cases.add(arguments(role, entry.getKey(), role.atLeast(entry.getValue())));
            }
        }
        cases.add(arguments(null, SWBlogPermission.BACKEND_ACCESS, false));
        cases.add(arguments(SWBlogRole.WEBMASTER, "unknown.permission", false));
        cases.add(arguments(SWBlogRole.WEBMASTER, null, false));
        return cases.stream();
    }

    @ParameterizedTest(name = "{0} × {1} -> {2}")
    @MethodSource("matrix")
    void rolePermissionMatrix(SWBlogRole role, String permission, boolean expected) {
        assertEquals(expected, SWBlogRolePermissions.allows(role, permission));
        if (permission != null) {
            assertNotNull(SWBlogRolePermissions.describe(permission));
            assertFalse(SWBlogRolePermissions.describe(permission).isBlank());
        }
    }

    @ParameterizedTest
    @MethodSource("roleCodes")
    void roleCodeRoundTrip(byte code, SWBlogRole expected) {
        assertEquals(expected, SWBlogRole.fromCode(code));
        assertTrue(SWBlogRole.isValidCode(code));
    }

    @ParameterizedTest
    @ValueSource(bytes = {9, 99, -1})
    void invalidRoleCodeFallsBackToMember(byte code) {
        assertFalse(SWBlogRole.isValidCode(code));
        assertEquals(SWBlogRole.MEMBER, SWBlogRole.fromCode(code));
    }

    static Stream<Arguments> roleCodes() {
        return Stream.of(
                arguments((byte) 0, SWBlogRole.MEMBER),
                arguments((byte) 1, SWBlogRole.AUTHOR),
                arguments((byte) 2, SWBlogRole.EDITOR),
                arguments((byte) 3, SWBlogRole.ADMIN),
                arguments((byte) 4, SWBlogRole.WEBMASTER));
    }
}
