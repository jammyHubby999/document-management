package com.jammyhubby.document_management.dto;

import com.jammyhubby.document_management.entity.Status;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Getter
@Setter
public class DocumentFilterPageRequest {
    private Integer page = 0;
    private Integer size = 10;
    private LocalDateTime createdDateFrom;
    private LocalDateTime createdDateTo;
    private String author;
    private Status status;

    public Pageable toPageable() {
        return PageRequest.of(page, size);
    }

    // Валидация диапазона дат
    public boolean isValidDateRange() {
        if (createdDateFrom == null || createdDateTo == null) return true;
        return !createdDateFrom.isAfter(createdDateTo);
    }
}
