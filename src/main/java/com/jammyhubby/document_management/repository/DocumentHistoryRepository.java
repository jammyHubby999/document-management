package com.jammyhubby.document_management.repository;

import com.jammyhubby.document_management.entity.DocumentHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentHistoryRepository extends JpaRepository<DocumentHistory, Long> {
    List<DocumentHistory> findByDocumentId(Long documentId);
}
