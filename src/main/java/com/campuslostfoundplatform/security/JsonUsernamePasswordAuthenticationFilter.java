package com.campuslostfoundplatform.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.Map;

// 这个过滤器将替代Spring Security默认的UsernamePasswordAuthenticationFilter来处理JSON登录
public class JsonUsernamePasswordAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final ObjectMapper objectMapper;

    public JsonUsernamePasswordAuthenticationFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        // 设置这个过滤器应该处理的登录URL和方法
        setFilterProcessesUrl("/api/auth/login"); // 必须和SecurityConfig中的loginProcessingUrl一致
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        // 确保请求方法是POST且内容类型是JSON
        if (!request.getMethod().equals("POST") || !request.getContentType().contains("application/json")) {
            throw new AuthenticationServiceException("Authentication method not supported or Content-Type not JSON: " + request.getMethod());
        }

        String username = null;
        String password = null;

        try {
            // 从请求体中读取JSON数据
            Map<String, String> loginRequest = objectMapper.readValue(request.getInputStream(), Map.class);

            username = loginRequest.get("username"); // 从JSON中获取用户名，键名必须是"username"
            password = loginRequest.get("password"); // 从JSON中获取密码，键名必须是"password"

            System.out.println("Attempting JSON login with username: " + username + " and password (truncated): " + (password != null ? password.substring(0, Math.min(password.length(), 5)) + "..." : "null"));

        } catch (IOException e) {
            System.err.println("Error parsing JSON login request: " + e.getMessage());
            throw new AuthenticationServiceException("Failed to parse authentication request body.", e);
        }

        if (username == null) {
            username = "";
        }
        if (password == null) {
            password = "";
        }

        username = username.trim();

        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(username, password);

        setDetails(request, authRequest);

        return this.getAuthenticationManager().authenticate(authRequest);
    }
}