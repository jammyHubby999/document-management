package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.entity.Action;
import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.entity.DocumentHistory;
import com.jammyhubby.document_management.entity.Registry;
import com.jammyhubby.document_management.entity.Status;
import com.jammyhubby.document_management.exception.EntityNotFoundException;
import com.jammyhubby.document_management.repository.DocumentRepository;
import com.jammyhubby.document_management.repository.RegistryRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DocumentOperationService {

    private final DocumentRepository documentRepository;
    private final RegistryRepository registryRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void submitDocument(Long id, String initiator){
        Document document = documentRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Document with id = " + id + " is not found"));

        if (document.getStatus() != Status.DRAFT) {
            throw new IllegalStateException("Document with id = " + id + " is not in DRAFT status");
        }
        document.setStatus(Status.SUBMITTED);
        DocumentHistory history = DocumentHistory.builder()
                                                 .document(document)
                                                 .initiator(initiator)
                                                 .date(LocalDateTime.now())
                                                 .action(Action.SUBMIT)
                                                 .comment("submit document")
                                                 .build();
        document.getHistory().add(history);
        documentRepository.save(document);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void approveDocument(Long id, String initiator) {
        Document document = documentRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Document with id = " + id + " is not found"));

        if (document.getStatus() != Status.SUBMITTED) {
            throw new IllegalStateException("Document with id = " + id + " is not in SUBMITTED status");
        }
        document.setStatus(Status.APPROVED);
        DocumentHistory history = DocumentHistory.builder()
                                                 .document(document)
                                                 .initiator(initiator)
                                                 .date(LocalDateTime.now())
                                                 .action(Action.APPROVE)
                                                 .comment("approve document")
                                                 .build();
        document.getHistory().add(history);
        documentRepository.save(document);
        Registry registry = Registry.builder()
                                    .document(document)
                                    .approvedAt(LocalDateTime.now())
                                    .build();
        registryRepository.save(registry);
    }

}
