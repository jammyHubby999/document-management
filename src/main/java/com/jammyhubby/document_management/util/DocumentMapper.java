package com.jammyhubby.document_management.util;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentHistoryDto;
import com.jammyhubby.document_management.dto.DocumentResponse;
import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.entity.DocumentHistory;
import com.jammyhubby.document_management.entity.Status;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {
    public Document constructDocument(CreateDocumentRequest request){
        return Document.builder()
                       .number(UUID.randomUUID())
                       .author(request.getAuthor())
                       .name(request.getName())
                       .status(Status.DRAFT)
                       .createdAt(LocalDateTime.now())
                       .updatedAt(LocalDateTime.now())
                       .build();
    }

    public DocumentResponse toDocumentDto(Document document){
        return DocumentResponse.builder()
                               .id(document.getId())
                               .number(document.getNumber())
                               .author(document.getAuthor())
                               .name(document.getName())
                               .status(document.getStatus())
                               .createdAt(document.getCreatedAt())
                               .updatedAt(document.getUpdatedAt())
                               .history(toDocumentHistoryDtoList(document.getHistory()))
                               .build();
    }

    public DocumentResponse toDocumentDtoWithoutHistory(Document document){
        return DocumentResponse.builder()
                               .id(document.getId())
                               .number(document.getNumber())
                               .author(document.getAuthor())
                               .name(document.getName())
                               .status(document.getStatus())
                               .createdAt(document.getCreatedAt())
                               .updatedAt(document.getUpdatedAt())
                               .build();
    }

    public List<DocumentResponse> toDocumentDtoList(List<Document> documents){
        return documents.stream().map(this::toDocumentDtoWithoutHistory).toList();
    }

    public Page<DocumentResponse> toDocumentDtoPage(Page<Document> documentPage){
        return documentPage.map(document -> new DocumentResponse(
                document.getId(),
                document.getNumber(),
                document.getAuthor(),
                document.getName(),
                document.getStatus(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        ));
    }

    public DocumentHistoryDto toDocumentHistoryDto(DocumentHistory documentHistory){
        return DocumentHistoryDto.builder()
                                 .id(documentHistory.getId())
                                 .initiator(documentHistory.getInitiator())
                                 .date(documentHistory.getDate())
                                 .action(documentHistory.getAction())
                                 .comment(documentHistory.getComment())
                                 .build();
    }

    private List<DocumentHistoryDto> toDocumentHistoryDtoList(List<DocumentHistory> documentHistoryList){
        return documentHistoryList.stream().map(this::toDocumentHistoryDto).toList();
    }
}
