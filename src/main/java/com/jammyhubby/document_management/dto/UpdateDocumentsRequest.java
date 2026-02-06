package com.jammyhubby.document_management.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDocumentsRequest {

    private List<Long> ids;

    @NotBlank(message = "initiator не может быть пустым или состоять из пробелов")
    private String initiator;
}
