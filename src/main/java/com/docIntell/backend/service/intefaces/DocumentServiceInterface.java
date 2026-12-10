package com.docIntell.backend.service.intefaces;

import com.docIntell.backend.dto.DocumentResponseDto;
import com.docIntell.backend.repository.DocumentMetaDataRespository;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentServiceInterface {

    DocumentResponseDto uploadDocument(MultipartFile file);

    List<DocumentResponseDto> uploadMultipleDocuments(List<MultipartFile> files);
}
