package com.jammyhubby.documentgenerator.service;

import com.jammyhubby.documentgenerator.config.GeneratorConfig;
import com.jammyhubby.documentgenerator.dto.CreateDocumentRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentGeneratorService implements CommandLineRunner {

    private final RestTemplate restTemplate;
    private final GeneratorConfig generatorConfig;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting document generator...");
        log.info("Target: {} documents", generatorConfig.getDocumentsCount());
        generateDocuments();
        log.info("Document generation completed successfully!");
        System.exit(0);
    }

    private void generateDocuments() {
        for (int i = 0; i < generatorConfig.getDocumentsCount(); i++) {
            try {
                CreateDocumentRequest request = CreateDocumentRequest.builder()
                                                                     .author("Document-Generator")
                                                                     .name("Document " + i)
                                                                     .build();
                ResponseEntity<Void> response = restTemplate.postForEntity(
                        generatorConfig.getApiUrl() + "/document/create",
                        request,
                        Void.class
                );
                if (response.getStatusCode().is2xxSuccessful()) {
                    log.info("Generated {} documents", i + 1);
                } else {
                    log.warn("Failed to create document {}: {}", i + 1, response.getStatusCode());
                }
            } catch (Exception e) {
                log.error("Error creating document {}: {}", i + 1, e.getMessage());
            }

        }

    }

}
