package com.jammyhubby.document_management.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Getter
@Setter
public class DocumentSortPageRequest {
    private Integer page = 0;
    private Integer size = 10;
    private String sortField = "name";
    private String sortDirection = "asc";

    public Pageable toPageable() {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDirection), sortField));
    }
}
