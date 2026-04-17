package com.protfolio.api.demo.common;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
                                    throws ServletException, IOException {

        /*
        ログ出力項目
        - HTTPメソッド
        - URI
        - ステータスコード
        - 処理時間
         */
        long startTime = System.currentTimeMillis();

        // requestID生成
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);

        response.setHeader("X-Request-Id", requestId);

        String method =  request.getMethod();
        String Uri = request.getRequestURI();
        String queryString = request.getQueryString();
        String fullPath = (queryString == null) ? Uri : Uri + "?" + queryString;

        log.info("START {} {}", method, fullPath);
        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis();
            int status = response.getStatus();
            log.info("END {} {} -> status={} duration={}ms", method, fullPath, status, duration - startTime);
            MDC.clear();;
        }
        }
}
