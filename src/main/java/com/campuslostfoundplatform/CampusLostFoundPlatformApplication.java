package com.campuslostfoundplatform;

import com.campuslostfoundplatform.entity.User;
import com.campuslostfoundplatform.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.cache.annotation.EnableCaching; // 1. 移除此行
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
// @EnableCaching // 2. 移除此注解
public class CampusLostFoundPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusLostFoundPlatformApplication.class, args);
    }

    /**
     * 将 BCryptPasswordEncoder 声明为一个 Spring Bean。
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 定义一个CommandLineRunner Bean，用于在应用启动时创建默认管理员用户。
     */
    @Bean
    public CommandLineRunner createDefaultAdminUser(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        return args -> {
            final String ADMIN_USERNAME = "admin";
            final String ADMIN_PASSWORD = "admin_password";
            final String ADMIN_EMAIL = "admin@example.com";

            // 检查管理员用户是否存在
            if (!userRepository.existsByUsername(ADMIN_USERNAME)) {
                User adminUser = new User();
                adminUser.setUsername(ADMIN_USERNAME);
                adminUser.setPassword(passwordEncoder.encode(ADMIN_PASSWORD)); // 加密密码
                adminUser.setEmail(ADMIN_EMAIL);
                adminUser.setRole("ROLE_ADMIN"); // 设置为管理员角色

                userRepository.save(adminUser);
                System.out.println("--------------------------------------------------");
                System.out.println("--- 默认管理员用户已创建: Username: " + ADMIN_USERNAME + ", Password: " + ADMIN_PASSWORD + " ---");
                System.out.println("--------------------------------------------------");
            } else {
                System.out.println("--- 管理员用户 '" + ADMIN_USERNAME + "' 已存在。---");
            }
        };
    }
}
