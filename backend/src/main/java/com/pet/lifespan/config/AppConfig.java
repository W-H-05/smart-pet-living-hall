package com.pet.lifespan.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 应用配置属性
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    private Storage storage = new Storage();

    @Data
    public static class Storage {
        private String rootPath = "D:/jobs/smart-pet-living-hall/storage/";
        private String accessPath = "/storage/";
    }
}