package com.jammyhubby.document_management.repository;

import com.jammyhubby.document_management.entity.Registry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistryRepository extends JpaRepository<Registry, Long> {
}
