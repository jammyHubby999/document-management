package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.repository.DocumentRepository;
import com.jammyhubby.document_management.util.DocumentMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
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
    public List<DocumentResponse> getByIds(List<Long> ids) {
        List<Long> uniqueIds = ids.stream().distinct().toList();
        List<Document> documents = new ArrayList<>();
        for (Long id : uniqueIds) {
            Optional<Document> document = documentRepository.findById(id);
            document.ifPresent(documents::add);
        }
        return documentMapper.toDocumentDtoList(documents);
    }

}
