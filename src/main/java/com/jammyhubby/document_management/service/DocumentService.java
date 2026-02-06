package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentFilterPageRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import com.jammyhubby.document_management.dto.DocumentSortPageRequest;
import com.jammyhubby.document_management.dto.Statistic;
import com.jammyhubby.document_management.entity.ProcessingResult;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DocumentService {
    DocumentResponse create(CreateDocumentRequest request);
    DocumentResponse getById(Long id);
    Page<DocumentResponse> getByIds(List<Long> ids, DocumentSortPageRequest request);
    Page<DocumentResponse> getAll(DocumentFilterPageRequest request);
    Map<Long, ProcessingResult> trySubmit(List<Long> ids, String initiator);
    Map<Long, ProcessingResult> tryApprove(List<Long> ids, String initiator);
    Statistic testConcurrentApprove(Long id, int threads, int attempts) throws InterruptedException;
}
