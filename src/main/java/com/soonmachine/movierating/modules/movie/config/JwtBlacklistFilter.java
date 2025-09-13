package com.soonmachine.movierating.modules.movie.config;

import com.soonmachine.movierating.modules.movie.service.TokenBlacklistService;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

@Component
public class JwtBlacklistFilter implements Filter {

    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    public JwtBlacklistFilter(JwtUtil jwtUtil, TokenBlacklistService tokenBlacklistService) {
        this.jwtUtil = jwtUtil;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI();
        if (path.startsWith("/movie/userAccount/login") || path.startsWith("/movie/userAccount/register") || path.startsWith("/error")) {
            chain.doFilter(request, response);
            return;
        }

        String auth = req.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            try {
                String jti = jwtUtil.getJti(token);
                if (jti != null && tokenBlacklistService.isBlacklisted(jti)) {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"message\":\"Token已失效\"}");
                    return;
                }
            } catch (Exception e) {
                // 无效token，正常让后续安全机制处理；此处不拦截
            }
        }

        chain.doFilter(request, response);
    }
}


