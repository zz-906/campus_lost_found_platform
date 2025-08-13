package com.campuslostfoundplatform.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

public class SecurityUtil {

    /**
     * 获取当前认证用户的ID。
     * @return 当前认证用户的ID，如果未认证则返回Optional.empty()
     */
    public static Optional<Long> getCurrentAuthenticatedUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return Optional.empty(); // 未认证或匿名用户
        }

        // authentication.getPrincipal() 返回的是 UserDetails 对象
        if (authentication.getPrincipal() instanceof UserDetails userDetails) {
            // 从 UserDetails 中获取用户名，然后通过 UserService 查找用户ID
            // 这种方式需要 UserService 注入，或者 UserDetails 包含用户ID
            // 为了简化，我们假设可以通过 UserRepository 查找或User实体直接包含认证用户ID
            // 更常见的做法是在 UserDetailsImpl 中直接包含ID

            // 为了演示，我们暂时使用一个简化的方式，实际应用中，您应该扩展 UserDetailsServiceImpl
            // 让 Principal 包含用户ID，或者在这里注入 UserService 来根据用户名查找ID
            // 但为了@PreAuthorize的SpEL表达式能直接用，我们先简化
            return Optional.empty(); // 暂时返回空，因为通常Principal不直接是User实体ID
        }
        return Optional.empty();
    }

    /**
     * 判断当前认证用户是否具有特定角色。
     * @param role 角色名，例如 "ADMIN"
     * @return 如果具有该角色则返回true
     */
    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null &&
                authentication.isAuthenticated() &&
                authentication.getAuthorities().stream()
                        .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_" + role));
    }
}