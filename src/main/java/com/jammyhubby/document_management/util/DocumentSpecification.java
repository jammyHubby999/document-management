package com.jammyhubby.document_management.util;

import com.jammyhubby.document_management.dto.DocumentFilterPageRequest;
import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.entity.Status;
import java.time.LocalDateTime;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class DocumentSpecification {

    public Specification<Document> byAuthor(String author){
        return (root, query, cb) ->
                author == null ? null : cb.equal(root.get("author"), author);
    }

    public Specification<Document> byStatus(Status status){
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

    public Specification<Document> byDateRange(LocalDateTime dateFrom, LocalDateTime dateTo){
        return (root, query, cb) -> {
            if (dateFrom == null && dateTo == null) return null;
            if (dateFrom != null && dateTo != null) return cb.between(root.get("createdAt"), dateFrom, dateTo);
            if (dateFrom != null) return cb.greaterThanOrEqualTo(root.get("createdAt"), dateFrom);
            return cb.lessThanOrEqualTo(root.get("createdAt"), dateTo);
        };
    }

    public Specification<Document> buildSpecification(DocumentFilterPageRequest request){
        return Specification.where(byAuthor(request.getAuthor())
                .and(byStatus(request.getStatus())
                .and(byDateRange(request.getCreatedDateFrom(), request.getCreatedDateTo()))));
    }
}
