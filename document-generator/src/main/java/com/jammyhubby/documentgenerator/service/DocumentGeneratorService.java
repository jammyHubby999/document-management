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
        long startTime = System.currentTimeMillis();
        log.info("Нужно сгенерировать: {} документ(-ов, -а)", generatorConfig.getDocumentsCount());
        generateDocuments();
        long totalTime = System.currentTimeMillis() - startTime;
        log.info("Генерация завершена! Время {} мс", totalTime);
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
                    log.info("Сгенерировано {} документ(-ов, -а)", i + 1);
                } else {
                    log.warn("Не удалось сгенерировать документ {}: {}", i + 1, response.getStatusCode());
                }
            } catch (Exception e) {
                log.error("Ошибка генерации документов : {}", e.getMessage());
            }

        }

    }

}
