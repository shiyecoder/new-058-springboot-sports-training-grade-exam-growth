package com.yuntu.sport.common;

import lombok.Data;

/**
 * 登录态上下文，由 AuthInterceptor 写入，业务层通过 LoginUser.xxx() 取当前登录人。
 * 用 ThreadLocal 保存，请求结束在 afterCompletion 中清理，避免线程池复用串号。
 *
 * 角色（对应需求文档 1.3）：
 *   ORG     机构——课程与考级标准、排考、证书发放、系统设置
 *   COACH   教练——上课点名、填写评语、考级评定
 *   PARENT  家长——查看课时与成长档案、报名考级、缴费
 */
@Data
public class LoginUser {

    private Long userId;
    private String username;
    private String realName;
    private String roleCode;

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long id() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getUserId();
    }

    public static String role() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getRoleCode();
    }

    public static String realName() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getRealName();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
