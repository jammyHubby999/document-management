package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DocumentService {
    DocumentResponse create(CreateDocumentRequest request);
    DocumentResponse getById(Long id);
    Page<DocumentResponse> getByIds(List<Long> ids, Pageable pageable);
    Page<DocumentResponse> getAll(Pageable pageable);
}
