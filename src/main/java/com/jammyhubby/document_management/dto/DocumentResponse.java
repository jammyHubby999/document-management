package com.jammyhubby.document_management.dto;

import com.jammyhubby.document_management.entity.Status;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private Long id;

    private UUID number;

    private String author;

    private String name;

    private Status status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private List<DocumentHistoryDto> history;
}
