package com.jammyhubby.documentgenerator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DocumentGeneratorApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(DocumentGeneratorApplication.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.run(args);
    }

}
