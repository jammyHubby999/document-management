package com.jammyhubby.document_management.service;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.entity.ProcessingResult;
import com.jammyhubby.document_management.entity.Status;
import com.jammyhubby.document_management.exception.EntityNotFoundException;
import com.jammyhubby.document_management.repository.DocumentRepository;
import com.jammyhubby.document_management.util.DocumentMapper;
import jakarta.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DocumentServiceImplTest {

    @Mock
    private DocumentMapper documentMapper;

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private DocumentOperationService documentOperationService;

    @InjectMocks
    private DocumentServiceImpl documentService;

    private Document testDocument;
    private DocumentResponse testDocumentResponse;
    private CreateDocumentRequest createRequest;

    @BeforeEach
    void setUp() {
        testDocument = Document.builder()
                               .id(1L)
                               .number(UUID.randomUUID())
                               .author("Тест")
                               .name("Тестовый документ")
                               .status(Status.DRAFT)
                               .createdAt(LocalDateTime.now())
                               .updatedAt(LocalDateTime.now())
                               .version(0)
                               .build();
        testDocumentResponse = DocumentResponse.builder()
                                               .id(1L)
                                               .number(testDocument.getNumber())
                                               .author("Тест")
                                               .name("Тестовый документ")
                                               .status(Status.DRAFT)
                                               .createdAt(testDocument.getCreatedAt())
                                               .updatedAt(testDocument.getUpdatedAt())
                                               .build();

        createRequest = CreateDocumentRequest.builder()
                                             .author("Тест")
                                             .name("Тестовый документ")
                                             .build();
    }

    @Test
    @DisplayName("Создание документа - успешно")
    void createDocument_success() {
        Mockito.when(documentMapper.constructDocument(createRequest)).thenReturn(testDocument);
        Mockito.when(documentRepository.save(testDocument)).thenReturn(testDocument);
        Mockito.when(documentMapper.toDocumentDto(testDocument)).thenReturn(testDocumentResponse);

        DocumentResponse result = documentService.create(createRequest);

        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getId()).isEqualTo(1L);
        Assertions.assertThat(result.getAuthor()).isEqualTo("Тест");
        Assertions.assertThat(result.getStatus()).isEqualTo(Status.DRAFT);

        Mockito.verify(documentMapper).constructDocument(createRequest);
        Mockito.verify(documentRepository).save(testDocument);
        Mockito.verify(documentMapper).toDocumentDto(testDocument);

    }

    @Test
    @DisplayName("Получение документа по ID - успешно")
    void getById_success() {
        Long documentId = 1L;
        Mockito.when(documentRepository.findByIdOrThrow(documentId)).thenReturn(testDocument);
        Mockito.when(documentMapper.toDocumentDto(testDocument)).thenReturn(testDocumentResponse);

        DocumentResponse result = documentService.getById(documentId);

        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getId()).isEqualTo(documentId);
        Assertions.assertThat(result.getAuthor()).isEqualTo(testDocument.getAuthor());

        Mockito.verify(documentRepository).findByIdOrThrow(documentId);
        Mockito.verify(documentMapper).toDocumentDto(testDocument);
    }

    @Test
    @DisplayName("Получение документа по ID - не найден")
    void getById_notFound() {
        Long documentId = 999L;
        Mockito.when(documentRepository.findByIdOrThrow(documentId))
                .thenThrow(new EntityNotFoundException("Document not found"));

        Assertions.assertThatThrownBy(() -> documentService.getById(documentId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Document not found");

        Mockito.verify(documentRepository).findByIdOrThrow(documentId);
        Mockito.verify(documentMapper, Mockito.never()).toDocumentDto(Mockito.any());
    }

    @Test
    @DisplayName("Пакетный submit - все документы успешно")
    void trySubmit_allSuccess() {
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        String initiator = "user1";

        Mockito.doNothing().when(documentOperationService).submitDocument(Mockito.anyLong(), Mockito.eq(initiator));

        Map<Long, ProcessingResult> results = documentService.trySubmit(ids, initiator);

        Assertions.assertThat(results).hasSize(3);
        Assertions.assertThat(results).containsEntry(1L, ProcessingResult.SUCCESS);
        Assertions.assertThat(results).containsEntry(2L, ProcessingResult.SUCCESS);
        Assertions.assertThat(results).containsEntry(3L, ProcessingResult.SUCCESS);

        Mockito.verify(documentOperationService, Mockito.times(3)).submitDocument(Mockito.anyLong(), Mockito.eq(initiator));
    }

    @Test
    @DisplayName("Пакетный submit - смешанные результаты (успех, конфликт, не найден)")
    void trySubmit_mixedResults() {
        List<Long> ids = Arrays.asList(1L, 2L, 3L, 4L);
        String initiator = "user1";

        // Документ 1 - успех
        Mockito.doNothing().when(documentOperationService).submitDocument(1L, initiator);

        // Документ 2 - конфликт (неправильный статус)
        Mockito.doThrow(new IllegalStateException("Not in DRAFT status"))
                .when(documentOperationService).submitDocument(2L, initiator);

        // Документ 3 - конфликт OptimisticLockException
        Mockito.doThrow(new OptimisticLockException())
               .when(documentOperationService).submitDocument(3L, initiator);

        // Документ 4 - не найден
        Mockito.doThrow(new EntityNotFoundException("Document not found"))
                .when(documentOperationService).submitDocument(4L, initiator);

        Map<Long, ProcessingResult> results = documentService.trySubmit(ids, initiator);

        Assertions.assertThat(results).hasSize(4);
        Assertions.assertThat(results).containsEntry(1L, ProcessingResult.SUCCESS);
        Assertions.assertThat(results).containsEntry(2L, ProcessingResult.CONFLICT);
        Assertions.assertThat(results).containsEntry(3L, ProcessingResult.CONFLICT);
        Assertions.assertThat(results).containsEntry(4L, ProcessingResult.NOT_FOUND);

        Mockito.verify(documentOperationService).submitDocument(1L, initiator);
        Mockito.verify(documentOperationService).submitDocument(2L, initiator);
        Mockito.verify(documentOperationService).submitDocument(3L, initiator);
        Mockito.verify(documentOperationService).submitDocument(4L, initiator);
    }

    @Test
    @DisplayName("Пакетный submit - неизвестная ошибка возвращает ERROR")
    void trySubmit_unknownError() {
        Long documentId = 1L;
        String initiator = "user1";

        Mockito.doThrow(new RuntimeException("Unexpected error"))
                .when(documentOperationService).submitDocument(documentId, initiator);

        Map<Long, ProcessingResult> results = documentService.trySubmit(
                Collections.singletonList(documentId), initiator);

        Assertions.assertThat(results).hasSize(1);
        Assertions.assertThat(results).containsEntry(documentId, ProcessingResult.ERROR);
    }

    @Test
    @DisplayName("Пакетный approve - все документы успешно")
    void tryApprove_allSuccess() {
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        String initiator = "approver";

        Mockito.doNothing().when(documentOperationService).approveDocument(Mockito.anyLong(), Mockito.eq(initiator));

        Map<Long, ProcessingResult> results = documentService.tryApprove(ids, initiator);

        Assertions.assertThat(results).hasSize(3);
        Assertions.assertThat(results).containsEntry(1L, ProcessingResult.SUCCESS);
        Assertions.assertThat(results).containsEntry(2L, ProcessingResult.SUCCESS);
        Assertions.assertThat(results).containsEntry(3L, ProcessingResult.SUCCESS);

        Mockito.verify(documentOperationService, Mockito.times(3)).approveDocument(Mockito.anyLong(), Mockito.eq(initiator));
    }

    @Test
    @DisplayName("Пакетный approve - частичные результаты (успех, конфликт, не найден)")
    void tryApprove_partialResults() {
        List<Long> ids = Arrays.asList(1L, 2L, 3L, 4L);
        String initiator = "approver";

        // Документ 1 - успех
        Mockito.doNothing().when(documentOperationService).approveDocument(1L, initiator);

        // Документ 2 - конфликт (неправильный статус)
        Mockito.doThrow(new IllegalStateException("Not in SUBMITTED status"))
                .when(documentOperationService).approveDocument(2L, initiator);

        // Документ 3 - не найден
        Mockito.doThrow(new EntityNotFoundException("Document not found"))
                .when(documentOperationService).approveDocument(3L, initiator);

        // Документ 4 - конфликт OptimisticLockException
        Mockito.doThrow(new OptimisticLockException())
                .when(documentOperationService).approveDocument(4L, initiator);

        Map<Long, ProcessingResult> results = documentService.tryApprove(ids, initiator);

        Assertions.assertThat(results).hasSize(4);
        Assertions.assertThat(results).containsEntry(1L, ProcessingResult.SUCCESS);
        Assertions.assertThat(results).containsEntry(2L, ProcessingResult.CONFLICT);
        Assertions.assertThat(results).containsEntry(3L, ProcessingResult.NOT_FOUND);
        Assertions.assertThat(results).containsEntry(4L, ProcessingResult.CONFLICT);
    }

    @Test
    @DisplayName("Откат approve при ошибке записи в реестр - проверка атомарности")
    void approveDocument_registryError_shouldRollback() {

    }
}