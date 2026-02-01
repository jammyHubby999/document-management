package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import java.util.List;

public interface DocumentService {
    DocumentResponse create(CreateDocumentRequest request);
    DocumentResponse getById(Long id);
    List<DocumentResponse> getByIds(List<Long> ids);
}
