package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.entity.Status;
import com.jammyhubby.document_management.repository.DocumentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledTaskService {

    @Value("${document.batch:10}")
    private int batchSize;

    private final DocumentRepository documentRepository;

    private final DocumentOperationService documentOperationService;

    @Scheduled(fixedRateString = "${document.submit.worker.rate:1200000}")
    private void submitWorker(){
        long startTime = System.currentTimeMillis();
        List<Document> documents = documentRepository.findAllByStatus(Status.DRAFT.toString(), batchSize);
        int submitted = 0;
        if (!documents.isEmpty()){
            for (Document document : documents) {
                try {
                    documentOperationService.submitDocument(document.getId(), "Submit Worker");
                    submitted++;
                    log.info("Submit Worker - Обработано {}, осталось {}", submitted, documents.size() - submitted);
                } catch (Exception e) {
                    log.error("Submit Worker - Не смог обработать документ id = {}", document.getId());
                }
            }
            long totalTime = System.currentTimeMillis() - startTime;
            log.info("Submit Worker - Обработка завершена, время обработки {} мс", totalTime);
        } else {
            log.info("Submit Worker - Нет документов для обработки");
        }

    }

    @Scheduled(fixedRateString = "${document.approve.worker.rate:1800000}")
    private void approveWorker(){
        long startTime = System.currentTimeMillis();
        List<Document> documents = documentRepository.findAllByStatus(Status.SUBMITTED.toString(), batchSize);
        int approved = 0;
        if (!documents.isEmpty()){
            for (Document document : documents) {
                try {
                    documentOperationService.approveDocument(document.getId(), "Approve Worker");
                    approved++;
                    log.info("Approve Worker - Обработано {}, осталось {}", approved, documents.size() - approved);
                } catch (Exception e) {
                    log.error("Approve Worker - Не смог обработать документ id = {}", document.getId());
                }
            }
            long totalTime = System.currentTimeMillis() - startTime;
            log.info("Approve Worker - Обработка завершена, время обработки {} мс", totalTime);
        } else {
            log.info("Approve Worker - Нет документов для обработки");
        }
    }
}
