package com.jammyhubby.document_management.it;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jammyhubby.document_management.entity.Action;
import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.entity.DocumentHistory;
import com.jammyhubby.document_management.entity.Registry;
import com.jammyhubby.document_management.entity.Status;
import com.jammyhubby.document_management.repository.DocumentHistoryRepository;
import com.jammyhubby.document_management.repository.DocumentRepository;
import com.jammyhubby.document_management.repository.RegistryRepository;
import com.jammyhubby.document_management.service.DocumentOperationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class DocumentOperationServiceIntegrationTest {
    @Autowired
    private DocumentOperationService documentOperationService;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentHistoryRepository documentHistoryRepository;

    @MockitoBean
    private RegistryRepository registryRepository;

    private Document submittedDocument;
    private Long documentId;

    @BeforeEach
    void setUp() {
        // Очищаем базу данных перед каждым тестом
        documentHistoryRepository.deleteAll();
        documentRepository.deleteAll();

        // Создаем тестовый документ в статусе SUBMITTED
        submittedDocument = Document.builder()
                                    .number(UUID.randomUUID())
                                    .author("Тест")
                                    .name("Тестовый документ для утверждения")
                                    .status(Status.SUBMITTED)
                                    .createdAt(LocalDateTime.now())
                                    .updatedAt(LocalDateTime.now())
                                    .version(0)
                                    .build();

        submittedDocument = documentRepository.save(submittedDocument);
        documentId = submittedDocument.getId();

        Document savedDoc = documentRepository.findById(documentId).orElseThrow();
        Assertions.assertThat(savedDoc.getStatus()).isEqualTo(Status.SUBMITTED);
    }

    @Test
    @DisplayName("При ошибке записи в реестр транзакция откатывается: документ НЕ добавляется в реестр и статус НЕ меняется")
    void whenRegistrySaveFails_thenDocumentNotInRegistryAndStatusNotChanged() {
        String initiator = "approver";

        Mockito.when(registryRepository.save(Mockito.any(Registry.class)))
               .thenThrow(new RuntimeException());

        Status initialStatus = documentRepository.findById(documentId)
                                                 .map(Document::getStatus)
                                                 .orElseThrow();

        Assertions.assertThat(initialStatus).isEqualTo(Status.SUBMITTED);

        assertThatThrownBy(() -> documentOperationService.approveDocument(1L, initiator))
                .isInstanceOf(RuntimeException.class);

        Document documentAfterRollback = documentRepository.findById(documentId).orElseThrow();
        Assertions.assertThat(documentAfterRollback.getStatus())
                .describedAs("Статус документа должен остаться SUBMITTED после отката транзакции")
                .isEqualTo(Status.SUBMITTED)
                .isEqualTo(initialStatus);

        Mockito.verify(registryRepository, Mockito.never()).save(Mockito.any(Registry.class));

        List<DocumentHistory> historyAfterRollback = documentHistoryRepository.findByDocumentId(documentId);

        Assertions.assertThat(historyAfterRollback)
                .describedAs("История не должна содержать запись об утверждении после отката транзакции")
                .extracting(DocumentHistory::getAction)
                .doesNotContain(Action.APPROVE);

        Assertions.assertThat(documentAfterRollback.getVersion())
                .describedAs("Версия документа не должна была увеличиться")
                .isEqualTo(0);

        Assertions.assertThat(documentAfterRollback.getUpdatedAt())
                .describedAs("Дата обновления документа не должна была измениться")
                .isEqualTo(submittedDocument.getUpdatedAt());
    }
}
