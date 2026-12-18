package com.integra.common.infrastrure.requestValidator.config;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class CachingRequestBodyFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (request instanceof HttpServletRequest) {
            HttpServletRequest httpServletRequest = (HttpServletRequest) request;
            
            // 🚨 Skip MCP endpoint completely
            if (httpServletRequest.getRequestURI().startsWith("/mcp")) {
                chain.doFilter(request, response);
                return;
            }
            String contentType = httpServletRequest.getContentType();
            String method = httpServletRequest.getMethod();

            boolean isJson = contentType != null && contentType.toLowerCase().startsWith(MediaType.APPLICATION_JSON_VALUE);
            boolean isMultipart = contentType != null && contentType.toLowerCase().startsWith(MediaType.MULTIPART_FORM_DATA_VALUE);
            boolean methodWithBody = "POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                    || "PATCH".equalsIgnoreCase(method);

            if (isMultipart || !methodWithBody || !isJson) {
                // Do NOT wrap multipart or non-JSON requests
                chain.doFilter(request, response);
                return;
            }
            

            CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(httpServletRequest);
            chain.doFilter(cachedRequest, response);
        } else {
            chain.doFilter(request, response);
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}

}
