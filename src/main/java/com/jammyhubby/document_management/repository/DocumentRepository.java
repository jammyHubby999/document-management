package com.jammyhubby.document_management.repository;

import com.jammyhubby.document_management.entity.Document;
import com.jammyhubby.document_management.exception.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long>,
        JpaSpecificationExecutor<Document> {

    @Query("SELECT d FROM Document d LEFT JOIN FETCH d.history WHERE d.id = :id")
    Optional<Document> findByIdWithHistory(@Param("id") Long id);

    default Document findByIdOrThrow(Long id) {
        return this.findByIdWithHistory(id).orElseThrow(
                () -> new EntityNotFoundException(
                        String.format("Документ с ID = %d не найден", id)
                )
        );
    }

    @Query("SELECT d FROM Document d WHERE d.id IN :ids")
    Page<Document> findAllByIds(@Param("ids") List<Long> ids, Pageable pageable);

    @Query(value = "SELECT * FROM documents d WHERE d.status = :status LIMIT :batchSize", nativeQuery = true)
    List<Document> findAllByStatus(@Param("status") String status, @Param("batchSize") int batchSize);
}
