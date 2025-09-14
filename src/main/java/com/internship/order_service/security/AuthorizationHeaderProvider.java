package com.internship.order_service.security;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AuthorizationHeaderProvider {
    public String getAuthorization() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes ra)) return null;
        HttpServletRequest req = ra.getRequest();
        String h = req.getHeader("Authorization");
        return h == null || h.isBlank() ? null : h;
    }
}

