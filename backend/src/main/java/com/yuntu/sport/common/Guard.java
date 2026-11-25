package com.yuntu.sport.common;

import java.util.Arrays;

/**
 * 角色守卫 / 归属守卫。
 *
 * 学员档案、上课记录、考级报名这几组接口教练与家长都要用（教练看自己的学员，家长看自己的孩子），
 * 路径前缀无法区分归属，所以在 Service 层显式校验，防止「家长查别人孩子的档案」「教练给别人学员打分」。
 */
public final class Guard {

    private Guard() {
    }

    /** 任一角色命中即通过 */
    public static void require(String... roles) {
        String current = LoginUser.role();
        if (current == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        if (Arrays.asList(roles).contains(current)) {
            return;
        }
        throw new BizException(403, "当前角色无权执行该操作");
    }

    public static boolean is(String role) {
        return role != null && role.equals(LoginUser.role());
    }

    /** 机构专属操作（建档、排考、发证、系统设置） */
    public static void org() {
        require("ORG");
    }
}
