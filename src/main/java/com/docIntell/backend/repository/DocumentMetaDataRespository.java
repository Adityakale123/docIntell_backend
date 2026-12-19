package com.docIntell.backend.repository;

import com.docIntell.backend.entity.DocumentMetaData;
import com.docIntell.backend.entity.DocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentMetaDataRespository extends JpaRepository<DocumentMetaData, UUID> {

    List<DocumentMetaData> findByStatus(DocumentStatus status);
    List<DocumentMetaData> findAllByOrderByCreatedAtDesc();
}
