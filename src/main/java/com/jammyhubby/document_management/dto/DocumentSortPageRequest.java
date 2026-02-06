package com.jammyhubby.document_management.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentSortPageRequest {
    private Integer page = 0;
    private Integer size = 10;
    private String sortField = "name";
    private String sortDirection = "asc";

}
