package com.jammyhubby.document_management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDocumentRequest {

    @NotBlank(message = "author не может быть пустым или состоять из пробелов")
    private String author;

    @NotBlank(message = "name не может быть пустым или состоять из пробелов")
    private String name;
}
