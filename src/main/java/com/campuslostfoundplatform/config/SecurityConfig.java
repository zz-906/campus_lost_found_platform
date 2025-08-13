////package com.campuslostfoundplatform.config;
////
////import com.campuslostfoundplatform.security.JwtAuthenticationFilter;
////import jakarta.servlet.http.HttpServletResponse;
////import org.springframework.beans.factory.annotation.Autowired;
////import org.springframework.context.annotation.Bean;
////import org.springframework.context.annotation.Configuration;
////import org.springframework.security.authentication.AuthenticationManager;
////import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
////import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
////import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
////import org.springframework.security.config.http.SessionCreationPolicy;
////import org.springframework.security.web.SecurityFilterChain;
////import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
////import org.springframework.web.cors.CorsConfiguration;
////import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
////
////import java.util.Arrays;
////
////@Configuration
////@EnableWebSecurity
////@EnableMethodSecurity(prePostEnabled = true)
////public class SecurityConfig {
////
////    @Autowired
////    private JwtAuthenticationFilter jwtAuthenticationFilter;
////
////    @Bean
////    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
////        return authenticationConfiguration.getAuthenticationManager();
////    }
////
////    @Bean
////    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
////        http
////                .csrf(csrf -> csrf.disable())
////                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
////                // 核心：设置Session管理为无状态(STATELESS)，因为JWT是无状态的
////                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
////                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) ->
////                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, authException.getMessage())))
////                .authorizeHttpRequests(authorize -> authorize
////                        // 公开访问的API，特别是登录和注册
////                        .requestMatchers("/api/auth/**").permitAll()
////                        .requestMatchers("/api/search/**").permitAll()
////                        // 其他所有请求都需要认证
////                        .anyRequest().authenticated()
////                );
////
////        // 核心：在标准的UsernamePasswordAuthenticationFilter之前，添加我们自己的JWT过滤器
////        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
////
////        return http.build();
////    }
////
////    @Bean
////    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
////        CorsConfiguration configuration = new CorsConfiguration();
////        configuration.setAllowedOrigins(Arrays.asList("*"));
////        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
////        configuration.setAllowedHeaders(Arrays.asList("*"));
////        // 对于JWT，凭证（Credentials）不是必须的，但CORS配置保留它也无妨
////        configuration.setAllowCredentials(true);
////
////        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
////        source.registerCorsConfiguration("/**", configuration);
////        return source;
////    }
////}
//
//
//package com.campuslostfoundplatform.config;
//
//import com.campuslostfoundplatform.security.JwtAuthenticationFilter;
//import com.campuslostfoundplatform.service.UserDetailsServiceImpl;
//import com.campuslostfoundplatform.security.JwtTokenProvider;
//import com.campuslostfoundplatform.security.JsonUsernamePasswordAuthenticationFilter; // 导入自定义JSON认证过滤器
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.AccountExpiredException;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.authentication.CredentialsExpiredException;
//import org.springframework.security.authentication.DisabledException;
//import org.springframework.security.authentication.LockedException;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.web.AuthenticationEntryPoint;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.AuthenticationFailureHandler;
//import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
//import org.springframework.security.web.authentication.HttpStatusEntryPoint;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // 用于addFilterAt定位
//import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
//import org.springframework.web.cors.CorsConfiguration;
//import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
//import org.springframework.web.filter.CorsFilter;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.io.IOException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//import org.springframework.http.HttpStatus;
//
//@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity
//public class SecurityConfig {
//
//    private final UserDetailsServiceImpl userDetailsService;
//    private final BCryptPasswordEncoder passwordEncoder;
//    private final JwtTokenProvider jwtTokenProvider;
//    private final ObjectMapper objectMapper; // 注入ObjectMapper
//
//    // 构造函数注入所有依赖，包括ObjectMapper
//    public SecurityConfig(UserDetailsServiceImpl userDetailsService,
//                          BCryptPasswordEncoder passwordEncoder,
//                          JwtTokenProvider jwtTokenProvider,
//                          ObjectMapper objectMapper) {
//        this.userDetailsService = userDetailsService;
//        this.passwordEncoder = passwordEncoder;
//        this.jwtTokenProvider = jwtTokenProvider;
//        this.objectMapper = objectMapper;
//    }
//
//    @Bean
//    public JwtAuthenticationFilter jwtAuthenticationFilter() {
//        return new JwtAuthenticationFilter();
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(
//            AuthenticationConfiguration authenticationConfiguration
//    ) throws Exception {
//        return authenticationConfiguration.getAuthenticationManager();
//    }
//
//    @Bean
//    public AuthenticationEntryPoint authenticationEntryPoint() {
//        return new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
//    }
//
//    @Bean
//    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
//        return (request, response, authentication) -> {
//            String jwt = jwtTokenProvider.generateToken(authentication);
//
//            Map<String, Object> body = new HashMap<>();
//            body.put("success", true);
//            body.put("message", "Login successful!");
//            body.put("token", jwt);
//            body.put("username", authentication.getName());
//            body.put("roles", authentication.getAuthorities()
//                    .stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()));
//            response.setStatus(HttpStatus.OK.value());
//            response.setContentType("application/json;charset=UTF-8");
//            response.getWriter().write(new ObjectMapper().writeValueAsString(body));
//            response.getWriter().flush();
//        };
//    }
//
//    @Bean
//    public AuthenticationFailureHandler authenticationFailureHandler() {
//        return (request, response, exception) -> {
//            response.setStatus(HttpStatus.UNAUTHORIZED.value());
//            response.setContentType("application/json;charset=UTF-8");
//            Map<String, String> error = new HashMap<>();
//            error.put("success", "false");
//
//            String msg = "Authentication failed.";
//            if (exception instanceof BadCredentialsException) {
//                msg = "Invalid username or password.";
//            } else if (exception instanceof DisabledException) {
//                msg = "User account is disabled.";
//            } else if (exception instanceof LockedException) {
//                msg = "User account is locked.";
//            } else if (exception instanceof AccountExpiredException) {
//                msg = "User account has expired.";
//            } else if (exception instanceof CredentialsExpiredException) {
//                msg = "User credentials have expired.";
//            } else {
//                msg = "Authentication failed: " + exception.getMessage();
//            }
//            error.put("message", msg);
//            response.getWriter().write(new ObjectMapper().writeValueAsString(error));
//            response.getWriter().flush();
//        };
//    }
//
//    // CORS 配置 Bean
//    @Bean
//    public CorsFilter corsFilter() {
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        CorsConfiguration config = new CorsConfiguration();
//        config.setAllowCredentials(true);
//        config.setAllowedOriginPatterns(Collections.singletonList("*"));
//        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "X-Requested-With", "remember-me"));
//        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
//        config.setMaxAge(3600L); // 预检请求的缓存时间（秒）
//        source.registerCorsConfiguration("/**", config);
//        return new CorsFilter(source);
//    }
//
//    // 自定义 JSON 认证过滤器 Bean
//    @Bean
//    public JsonUsernamePasswordAuthenticationFilter jsonUsernamePasswordAuthenticationFilter(
//            AuthenticationManager authenticationManager
//    ) {
//        JsonUsernamePasswordAuthenticationFilter filter = new JsonUsernamePasswordAuthenticationFilter(objectMapper);
//        filter.setAuthenticationManager(authenticationManager);
//        filter.setAuthenticationSuccessHandler(customAuthenticationSuccessHandler());
//        filter.setAuthenticationFailureHandler(authenticationFailureHandler());
//        return filter;
//    }
//
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(csrf -> csrf.disable())
//                .addFilterBefore(corsFilter(), UsernamePasswordAuthenticationFilter.class) // CORS 过滤器在认证之前
//                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 无状态会话
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/api/auth/**").permitAll() // 登录和注册API放行
//                        .anyRequest().authenticated() // 其他所有请求需要认证
//                )
//                .exceptionHandling(ex -> ex.authenticationEntryPoint(authenticationEntryPoint()))
//
//                // 移除了 formLogin() 整个块，改用自定义过滤器
//
//                .logout(logout -> logout
//                        .logoutUrl("/api/auth/logout")
//                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.OK))
//                        .permitAll()
//                );
//
//        // 将我们自定义的 JSON 认证过滤器添加到 Spring Security 过滤器链中
//        // 它会替代默认的UsernamePasswordAuthenticationFilter来处理 /api/auth/login 的POST请求
//        http.addFilterAt(jsonUsernamePasswordAuthenticationFilter(http.getSharedObject(AuthenticationManager.class)), UsernamePasswordAuthenticationFilter.class);
//
//        // 将 JwtAuthenticationFilter 添加在自定义的 JSON 过滤器之后，它负责所有非登录请求的JWT验证
//        http.addFilterAfter(jwtAuthenticationFilter(), JsonUsernamePasswordAuthenticationFilter.class);
//
//        return http.build();
//    }
//}

package com.campuslostfoundplatform.config;

import com.campuslostfoundplatform.security.JwtAuthenticationFilter;
import com.campuslostfoundplatform.service.UserDetailsServiceImpl;
import com.campuslostfoundplatform.security.JwtTokenProvider;
import com.campuslostfoundplatform.security.JsonUsernamePasswordAuthenticationFilter; // 导入自定义JSON认证过滤器

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // 用于addFilterAt定位
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper; // 注入ObjectMapper

    // 构造函数注入所有依赖，包括ObjectMapper
    public SecurityConfig(UserDetailsServiceImpl userDetailsService,
                          BCryptPasswordEncoder passwordEncoder,
                          JwtTokenProvider jwtTokenProvider,
                          ObjectMapper objectMapper) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.objectMapper = objectMapper;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration
    ) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
    }

    @Bean
    public AuthenticationSuccessHandler customAuthenticationSuccessHandler() {
        return (request, response, authentication) -> {
            String jwt = jwtTokenProvider.generateToken(authentication);

            Map<String, Object> body = new HashMap<>();
            body.put("success", true);
            body.put("message", "Login successful!");
            body.put("token", jwt);
            body.put("username", authentication.getName());
            body.put("roles", authentication.getAuthorities()
                    .stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()));
            response.setStatus(HttpStatus.OK.value());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(new ObjectMapper().writeValueAsString(body));
            response.getWriter().flush();
        };
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json;charset=UTF-8");
            Map<String, String> error = new HashMap<>();
            error.put("success", "false");

            String msg = "Authentication failed.";
            if (exception instanceof BadCredentialsException) {
                msg = "Invalid username or password.";
            } else if (exception instanceof DisabledException) {
                msg = "User account is disabled.";
            } else if (exception instanceof LockedException) {
                msg = "User account is locked.";
            } else if (exception instanceof AccountExpiredException) {
                msg = "User account has expired.";
            } else if (exception instanceof CredentialsExpiredException) {
                msg = "User credentials have expired.";
            } else {
                msg = "Authentication failed: " + exception.getMessage();
            }
            error.put("message", msg);
            response.getWriter().write(new ObjectMapper().writeValueAsString(error));
            response.getWriter().flush();
        };
    }

    // CORS 配置 Bean
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOriginPatterns(Collections.singletonList("*"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "X-Requested-With", "remember-me"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setMaxAge(3600L); // 预检请求的缓存时间（秒）
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }

    // 自定义 JSON 认证过滤器 Bean
    @Bean
    public JsonUsernamePasswordAuthenticationFilter jsonUsernamePasswordAuthenticationFilter(
            AuthenticationManager authenticationManager
    ) {
        JsonUsernamePasswordAuthenticationFilter filter = new JsonUsernamePasswordAuthenticationFilter(objectMapper);
        filter.setAuthenticationManager(authenticationManager);
        filter.setAuthenticationSuccessHandler(customAuthenticationSuccessHandler());
        filter.setAuthenticationFailureHandler(authenticationFailureHandler());
        return filter;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(corsFilter(), UsernamePasswordAuthenticationFilter.class) // CORS 过滤器在认证之前
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 无状态会话
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll() // 登录和注册API放行
                        // 新增：允许对 /api/images/** 路径的匿名访问
                        // 这将允许浏览器直接访问上传的图片，无需认证
                        .requestMatchers("/api/images/**").permitAll()
                        .anyRequest().authenticated() // 其他所有请求需要认证
                )
                .exceptionHandling(ex -> ex.authenticationEntryPoint(authenticationEntryPoint()))

                // 移除了 formLogin() 整个块，改用自定义过滤器

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.OK))
                        .permitAll()
                );

        // 将我们自定义的 JSON 认证过滤器添加到 Spring Security 过滤器链中
        // 它会替代默认的UsernamePasswordAuthenticationFilter来处理 /api/auth/login 的POST请求
        http.addFilterAt(jsonUsernamePasswordAuthenticationFilter(http.getSharedObject(AuthenticationManager.class)), UsernamePasswordAuthenticationFilter.class);

        // 将 JwtAuthenticationFilter 添加在自定义的 JSON 过滤器之后，它负责所有非登录请求的JWT验证
        http.addFilterAfter(jwtAuthenticationFilter(), JsonUsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
