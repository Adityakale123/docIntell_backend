package com.docIntell.backend.service.intefaces;

import com.docIntell.backend.dto.DocumentMetadataDto;
import com.docIntell.backend.dto.DocumentResponseDto;
import com.docIntell.backend.repository.DocumentMetaDataRespository;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface DocumentServiceInterface {

    DocumentResponseDto uploadDocument(MultipartFile file);

    List<DocumentResponseDto> uploadMultipleDocuments(List<MultipartFile> files);

    List<DocumentMetadataDto> getAllDocuments();

    DocumentMetadataDto getDocumentById(UUID id);

    void deleteDocument(UUID id);
}
