package com.yuntu.sport.common;

import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 鉴权拦截器：
 * 1) 解析 Authorization: Bearer &lt;token&gt;，写入 LoginUser
 * 2) 按路径前缀校验角色：未登录 401，角色不符 403
 *
 * 角色前缀约定（对应需求文档 1.3 的三个角色）：
 *   /api/org/**     机构后台（课程、级别、学员、排考、成绩、发证、系统设置）
 *   /api/coach/**   教练工作台（我的学员、上课打卡、考级评定）
 *   /api/parent/**  家长门户（我的孩子、成长档案、报名缴费）
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            write(response, 401, "未登录或登录已过期");
            return false;
        }
        LoginUser user;
        try {
            Claims c = jwtUtil.parse(token.substring(7));
            user = new LoginUser();
            user.setUserId(Long.valueOf(c.getSubject()));
            user.setUsername((String) c.get("username"));
            user.setRealName((String) c.get("realName"));
            user.setRoleCode((String) c.get("role"));
            LoginUser.set(user);
        } catch (Exception e) {
            write(response, 401, "登录令牌无效，请重新登录");
            return false;
        }

        String role = user.getRoleCode();
        if (uri.startsWith("/api/org/") && !"ORG".equals(role)) {
            return deny(response, "无权限访问机构后台接口");
        }
        if (uri.startsWith("/api/coach/") && !"COACH".equals(role)) {
            return deny(response, "无权限访问教练工作台接口");
        }
        if (uri.startsWith("/api/parent/") && !"PARENT".equals(role)) {
            return deny(response, "无权限访问家长门户接口");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUser.clear();
    }

    private boolean deny(HttpServletResponse response, String msg) throws IOException {
        write(response, 403, msg);
        return false;
    }

    private void write(HttpServletResponse response, int code, String msg) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + msg + "\",\"data\":null}");
    }
}
