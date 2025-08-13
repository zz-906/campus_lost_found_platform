package com.campuslostfoundplatform.service;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User; // 确保导入 Spring Security 的 User 类

import java.util.Collection;

public class CustomUserDetails extends User {

    private Long id; // 存储用户ID

    public CustomUserDetails(Long id, String username, String password, Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    // 您也可以在这里重写其他 UserDetails 方法，但通常不需要
}