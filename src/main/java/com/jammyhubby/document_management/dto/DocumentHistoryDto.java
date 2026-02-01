package com.jammyhubby.document_management.dto;

import com.jammyhubby.document_management.entity.Action;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentHistoryDto {

    private Long id;

    private String initiator;

    private LocalDateTime date;

    private Action action;

    private String comment;
}
