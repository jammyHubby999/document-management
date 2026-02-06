package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentFilterPageRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import com.jammyhubby.document_management.dto.DocumentSortPageRequest;
import com.jammyhubby.document_management.dto.Statistic;
import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.entity.ProcessingResult;
import com.jammyhubby.document_management.entity.Status;
import com.jammyhubby.document_management.exception.EntityNotFoundException;
import com.jammyhubby.document_management.repository.DocumentRepository;
import com.jammyhubby.document_management.util.DocumentMapper;
import com.jammyhubby.document_management.util.DocumentSpecification;
import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ValidationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentMapper documentMapper;
    private final DocumentRepository documentRepository;
    private final DocumentOperationService documentOperationService;
    private final DocumentSpecification documentSpecification;

    @Override
    public DocumentResponse create(CreateDocumentRequest request) {
        Document document = documentMapper.constructDocument(request);
        documentRepository.save(document);
        return documentMapper.toDocumentDto(document);
    }

    @Override
    public DocumentResponse getById(Long id) {
        Document document = documentRepository.findByIdOrThrow(id);
        return documentMapper.toDocumentDto(document);
    }

    @Override
    public Page<DocumentResponse> getByIds(List<Long> ids, DocumentSortPageRequest request) {
        validateIds(ids);
        List<Long> uniqueIds = ids.stream().distinct().toList();
        Pageable pageable = request.toPageable();
        Page<Document> documents = documentRepository.findAllByIds(uniqueIds, pageable);
        return documentMapper.toDocumentDtoPage(documents);
    }

    @Override
    public Page<DocumentResponse> getAll(DocumentFilterPageRequest request) {
        if (!request.isValidDateRange()) {
            throw new ValidationException("Дата 'createdDateFrom' не может быть позже 'createdDateTo'");
        }
        Specification<Document> spec = documentSpecification.buildSpecification(request);
        Page<Document> documents = documentRepository.findAll(spec, request.toPageable());
        return documentMapper.toDocumentDtoPage(documents);
    }

    @Override
    public Map<Long, ProcessingResult> trySubmit(List<Long> ids, String initiator) {
        validateIds(ids);
        Map<Long, ProcessingResult> results = new HashMap<>();
        for(Long id : ids){
            try {
                documentOperationService.submitDocument(id, initiator);
                results.put(id, ProcessingResult.SUCCESS);
            } catch (OptimisticLockException | IllegalStateException e) {
                results.put(id, ProcessingResult.CONFLICT);
            } catch (EntityNotFoundException e) {
                results.put(id, ProcessingResult.NOT_FOUND);
            } catch (Exception e) {
                results.put(id, ProcessingResult.ERROR);
            }
        }
        return results;
    }

    @Override
    public Map<Long, ProcessingResult> tryApprove(List<Long> ids, String initiator) {
        validateIds(ids);
        Map<Long, ProcessingResult> results = new HashMap<>();
        for (Long id : ids){
            try {
                documentOperationService.approveDocument(id, initiator);
                results.put(id, ProcessingResult.SUCCESS);
            } catch (OptimisticLockException | IllegalStateException e) {
                results.put(id, ProcessingResult.CONFLICT);
            } catch (EntityNotFoundException e) {
                results.put(id, ProcessingResult.NOT_FOUND);
            } catch (Exception e) {
                results.put(id, ProcessingResult.ERROR);
            }
        }
        return results;
    }

    @Override
    public Statistic testConcurrentApprove(Long id, int threads, int attempts) {
        log.info("Starting concurrent test for document {}: {} threads, {} attempts per thread",
                 id, threads, attempts);
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads * attempts);

        AtomicLong successCount = new AtomicLong(0);
        AtomicLong notSuccessCount = new AtomicLong(0);

        for(int t = 0; t < threads; t++){
            executor.submit(() -> {
                for (int attempt = 0; attempt < attempts; attempt++){
                    try {
                        documentOperationService.approveDocument(id, Thread.currentThread().getName());
                        successCount.incrementAndGet();
                        log.info("Thread {} attempt {} succeeded", Thread.currentThread().getName(), attempt);
                    } catch (ConstraintViolationException | DataIntegrityViolationException
                             | EntityNotFoundException | OptimisticLockException | IllegalStateException e) {
                        notSuccessCount.incrementAndGet();
                        log.info("Thread {} attempt {} failed", Thread.currentThread().getName(), attempt);
                    } catch (Exception e){
                        notSuccessCount.incrementAndGet();
                    } finally {
                        latch.countDown();
                    }
                }
            });
        }
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Concurrent test interrupted", e);
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        Status finalStatus = null;
        Optional<Document> document = documentRepository.findById(id);
        if (document.isPresent())
            finalStatus = document.get().getStatus();
        return new Statistic(successCount.get(), notSuccessCount.get(), finalStatus);
     }

    private void validateIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("Список id не может быть пустым");
        }
        if (ids.size() > 1000) {
            throw new IllegalArgumentException("Размер списка id не должен превышать 1000 элементов");
        }
    }

}
