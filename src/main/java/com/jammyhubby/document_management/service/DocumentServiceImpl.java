package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.repository.DocumentRepository;
import com.jammyhubby.document_management.util.DocumentMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentMapper documentMapper;
    private final DocumentRepository documentRepository;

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
    public Page<DocumentResponse> getByIds(List<Long> ids, Pageable pageable) {
        List<Long> uniqueIds = ids.stream().distinct().toList();
        Page<Document> documents = documentRepository.findAllByIds(uniqueIds, pageable);
        return documentMapper.toDocumentDtoPage(documents);
    }

    @Override
    public Page<DocumentResponse> getAll(Pageable pageable) {
        return null;
    }

}
