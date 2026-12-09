package com.collabnotes.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class OriginValidationFilter extends OncePerRequestFilter {
    private final String allowedOrigin;

    public OriginValidationFilter(@Value("${app.cors.allowed-origin}") String allowedOrigin) {
        this.allowedOrigin = allowedOrigin;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        boolean cookieAuthEndpoint = (path.endsWith("/auth/refresh") || path.endsWith("/auth/logout"))
                && "POST".equalsIgnoreCase(request.getMethod());
        if (cookieAuthEndpoint && !allowedOrigin.equals(request.getHeader("Origin"))) {
            response.sendError(HttpStatus.FORBIDDEN.value(), "Invalid request origin");
            return;
        }
        chain.doFilter(request, response);
    }
}
