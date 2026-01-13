package com.suxiaomin.deepimagepai.handler;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 请求日志过滤器 - 记录OCR回调的原始请求体
 */
@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 只记录OCR回调接口
        if ("/api/ocr/callback".equals(request.getRequestURI())) {
            // 使用ContentCachingRequestWrapper缓存请求体
            ContentCachingRequestWrapper wrappingRequest = new ContentCachingRequestWrapper(request);
            ContentCachingResponseWrapper wrappingResponse = new ContentCachingResponseWrapper(response);

            filterChain.doFilter(wrappingRequest, wrappingResponse);

            // 读取请求体
            byte[] content = wrappingRequest.getContentAsByteArray();
            if (content.length > 0) {
                String requestBody = new String(content, StandardCharsets.UTF_8);
                log.info("==========================================");
                log.info("OCR回调原始请求体: {}", requestBody);
                log.info("Content-Type: {}", request.getContentType());
                log.info("==========================================");
            }

            // 复制响应到原始response
            wrappingResponse.copyBodyToResponse();
        } else {
            filterChain.doFilter(request, response);
        }
    }
}
