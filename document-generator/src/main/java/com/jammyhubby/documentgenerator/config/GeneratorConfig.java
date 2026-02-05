package com.jammyhubby.documentgenerator.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "generator")
@Data
public class GeneratorConfig {
    private int documentsCount = 10;
    private String apiUrl = "http://localhost:8080";
    //private int delayMs = 10; // Пауза между запросами в миллисекундах
}
