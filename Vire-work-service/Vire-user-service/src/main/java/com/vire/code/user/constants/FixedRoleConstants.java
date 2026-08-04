package com.vire.code.user.constants;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 系统固定角色配置。
 *
 * 角色沿用数据库现有的 1、2、3 三个 ID，不修改用户与角色的关联关系。
 */
public final class FixedRoleConstants {

    public static final Long SUPER_ADMIN_ROLE_ID = 1L;
    public static final Long TEACHER_ROLE_ID = 2L;
    public static final Long STUDENT_ROLE_ID = 3L;

    public static final Integer SUPER_ADMIN_ACCOUNT_TYPE = 0;
    public static final Integer TEACHER_ACCOUNT_TYPE = 1;
    public static final Integer STUDENT_ACCOUNT_TYPE = 2;

    public static final String SUPER_ADMIN_ROLE_NAME = "超级管理员";
    public static final String TEACHER_ROLE_NAME = "教员用户";
    public static final String STUDENT_ROLE_NAME = "学员用户";

    public static final Set<Long> ROLE_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            SUPER_ADMIN_ROLE_ID,
            TEACHER_ROLE_ID,
            STUDENT_ROLE_ID
    )));

    private static final Set<String> TEACHER_PERMISSION_ROOT_CODES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "USER_DATA",
            "MODEL_DATA",
            "CASE_GROUP",
            "PERSONAL_SCENARIO",
            "REPLAY_FILE",
            "THREE_DIMENSION",
            "TWO_DIMENSION",
            "SYMBOL",
            "LOG",
            "SCENARIO",
            "ROLE_MANAGER",
            "TASK_MANAGER",
            "PLUGIN_ARTIFACT_MANAGER"
    )));

    private static final Set<String> STUDENT_PERMISSION_ROOT_CODES;

    static {
        Set<String> studentPermissionRootCodes = new HashSet<>(TEACHER_PERMISSION_ROOT_CODES);
        studentPermissionRootCodes.remove("ROLE_MANAGER");
        STUDENT_PERMISSION_ROOT_CODES = Collections.unmodifiableSet(studentPermissionRootCodes);
    }

    private FixedRoleConstants() {
    }

    public static boolean isFixedRole(Long roleId) {
        return ROLE_IDS.contains(roleId);
    }

    public static String getRoleName(Long roleId) {
        if (SUPER_ADMIN_ROLE_ID.equals(roleId)) {
            return SUPER_ADMIN_ROLE_NAME;
        }
        if (TEACHER_ROLE_ID.equals(roleId)) {
            return TEACHER_ROLE_NAME;
        }
        if (STUDENT_ROLE_ID.equals(roleId)) {
            return STUDENT_ROLE_NAME;
        }
        return "";
    }

    public static Long getRoleIdByAccountType(Integer accountType) {
        if (SUPER_ADMIN_ACCOUNT_TYPE.equals(accountType)) {
            return SUPER_ADMIN_ROLE_ID;
        }
        if (TEACHER_ACCOUNT_TYPE.equals(accountType)) {
            return TEACHER_ROLE_ID;
        }
        if (STUDENT_ACCOUNT_TYPE.equals(accountType)) {
            return STUDENT_ROLE_ID;
        }
        return null;
    }

    public static String getRoleNameByAccountType(Integer accountType) {
        return getRoleName(getRoleIdByAccountType(accountType));
    }

    public static Integer getAccountTypeByRoleId(Long roleId) {
        if (SUPER_ADMIN_ROLE_ID.equals(roleId)) {
            return SUPER_ADMIN_ACCOUNT_TYPE;
        }
        if (TEACHER_ROLE_ID.equals(roleId)) {
            return TEACHER_ACCOUNT_TYPE;
        }
        if (STUDENT_ROLE_ID.equals(roleId)) {
            return STUDENT_ACCOUNT_TYPE;
        }
        return null;
    }

    public static Set<String> getPermissionRootCodes(Long roleId) {
        if (TEACHER_ROLE_ID.equals(roleId)) {
            return TEACHER_PERMISSION_ROOT_CODES;
        }
        if (STUDENT_ROLE_ID.equals(roleId)) {
            return STUDENT_PERMISSION_ROOT_CODES;
        }
        return Collections.emptySet();
    }
}
