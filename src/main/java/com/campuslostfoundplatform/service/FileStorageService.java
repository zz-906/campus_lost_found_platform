package com.campuslostfoundplatform.service;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    // 1. 定义图片MIME类型白名单
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg",
            "image/png",
            "image/gif"
    );

    // 文件存储的根目录
    private final Path fileStorageLocation;

    public FileStorageService() {
        // 定义文件存储的根目录。
        // 在生产环境中，强烈建议从配置文件（如 application.properties/yml）读取此路径。
        // 例如：@Value("${file.upload-dir}") private String uploadDir;
        this.fileStorageLocation = Paths.get("./uploads").toAbsolutePath().normalize();
        logger.info("文件存储根目录初始化为: {}", this.fileStorageLocation);
    }

    @PostConstruct
    public void init() {
        try {
            // 尝试创建目录
            Files.createDirectories(this.fileStorageLocation);
            logger.info("文件存储目录已成功创建或已存在: {}", this.fileStorageLocation);
        } catch (Exception ex) {
            // 如果创建失败，记录错误并抛出运行时异常
            logger.error("无法创建用于存储上传文件的目录: {}", this.fileStorageLocation, ex);
            throw new RuntimeException("无法创建用于存储上传文件的目录！请检查权限或路径配置。", ex);
        }
    }

    public String storeFile(MultipartFile file) {
        // 2. 验证文件类型是否在白名单内
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            logger.warn("尝试上传不允许的文件类型: {}", contentType);
            throw new RuntimeException("文件类型不被允许！仅支持 JPEG, PNG, GIF 图片。");
        }

        // 3. 清理并验证原始文件名
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        if (originalFilename.contains("..")) {
            logger.warn("文件名包含无效的路径序列: {}", originalFilename);
            throw new RuntimeException("文件名包含无效的路径序列！ " + originalFilename);
        }

        // 4. 生成唯一的、安全的文件名
        String fileExtension = getFileExtension(originalFilename);
        String safeFileName = UUID.randomUUID().toString() + "." + fileExtension;
        logger.info("正在存储文件: {} -> {}", originalFilename, safeFileName);

        try {
            if (file.isEmpty()) {
                logger.warn("尝试存储空文件: {}", originalFilename);
                throw new RuntimeException("无法存储空文件！ " + originalFilename);
            }

            // 构建目标文件路径
            Path targetLocation = this.fileStorageLocation.resolve(safeFileName);
            logger.debug("目标文件路径: {}", targetLocation);

            // 将文件内容复制到目标路径
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }
            logger.info("文件 {} 已成功存储到 {}", safeFileName, targetLocation);

            // 5. 返回一个可供访问的URL路径
            // 假设你有一个/api/images/{filename}的接口来提供静态资源访问
            return "/api/images/" + safeFileName;

        } catch (IOException ex) {
            logger.error("无法存储文件 {}。请重试！", originalFilename, ex);
            throw new RuntimeException("无法存储文件 " + originalFilename + "。请重试！", ex);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null) return "";
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex == -1) ? "" : filename.substring(dotIndex + 1);
    }
}
