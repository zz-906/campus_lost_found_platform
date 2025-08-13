package com.campuslostfoundplatform.config; // 建议放在 config 包下

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置 /api/images/** 路径映射到本地的 ./uploads/ 目录
        // file: 前缀表示这是一个文件系统路径
        // 注意：这里的 "file:./uploads/" 必须与 FileStorageService 中定义的存储路径一致
        registry.addResourceHandler("/api/images/**")
                .addResourceLocations("file:./uploads/");
    }
}
