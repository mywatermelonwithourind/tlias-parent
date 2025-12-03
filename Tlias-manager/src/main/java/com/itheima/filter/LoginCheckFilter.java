package com.itheima.filter;

import com.itheima.utils.CurrentHolder;
import com.itheima.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
@WebFilter(urlPatterns = "/*") // ✅ 1. 取消注释，启用过滤器
public class LoginCheckFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Filter.super.init(filterConfig); // 可以省略
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        // 1. 获取请求路径
        String uri = req.getRequestURI();
        log.info("Filter请求路径: {}", uri);

        // ✅ 2. [新增] 处理 CORS 预检请求 (OPTIONS)
        // 如果不加这一段，前端发起的跨域请求会因为没有 token 而被拦截
        if ("OPTIONS".equals(req.getMethod())) {
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }

        // 3. 判断是否是登录请求
        if (uri.contains("login")) {
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }

        // 4. 获取token
        String token = req.getHeader("token");

        // 5. 判断是否存在token
        if (token == null || token.isEmpty()) {
            log.info("Token为空，拦截请求");
            resp.setStatus(401);
            return; // 记得 return 阻止后续代码执行
        }

        // 6. 校验token
        try {
            Claims claims = JwtUtils.parseJWT(token);
            Integer id = Integer.valueOf(claims.get("id").toString());

            // ✅ 关键点：将ID存入ThreadLocal，这样后面的 Controller 和 AOP 才能拿到
            CurrentHolder.setCurrentId(id);

            log.info("解析token成功: {}", claims);
        } catch (Exception e) {
            log.error("解析token失败: {}", e.getMessage());
            resp.setStatus(401);
            return;
        }

        // 7. 放行
        try {
            filterChain.doFilter(servletRequest, servletResponse);
        } finally {
            // ✅ 8. 清除当前线程的id (放在 finally 中确保一定执行，防止内存泄漏)
            CurrentHolder.remove();
        }
    }

    @Override
    public void destroy() {
        // Filter.super.destroy();
    }
}