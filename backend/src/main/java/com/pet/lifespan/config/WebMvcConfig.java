package com.pet.lifespan.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMvc配置 - 静态资源映射
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AppConfig appConfig;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将本地文件系统路径映射为HTTP访问路径
        String rootPath = appConfig.getStorage().getRootPath();
        String accessPath = appConfig.getStorage().getAccessPath();

        registry.addResourceHandler(accessPath + "**")
                .addResourceLocations("file:" + rootPath);
    }
}