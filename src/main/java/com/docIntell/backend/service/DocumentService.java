package com.docIntell.backend.service;

import com.docIntell.backend.entity.DocumentStatus;
import com.docIntell.backend.dto.DocumentResponseDto;
import com.docIntell.backend.entity.DocumentMetaData;
import com.docIntell.backend.repository.DocumentMetaDataRespository;
import com.docIntell.backend.service.intefaces.DocumentServiceInterface;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentService implements DocumentServiceInterface {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentMetaDataRespository documentMetaDataRespository ;
    private final JdbcTemplate jdbcTemplate;
    private final DocumentParserService documentParserService;
    private final DocumentIngestionService documentIngestionService;

    @Override
    public DocumentResponseDto uploadDocument(MultipartFile file) {

        String FileName=file.getName()!=null ? file.getOriginalFilename() : "Document";

        String ContentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        DocumentMetaData documentMetaData = DocumentMetaData
                .builder()
                .fileName(FileName)
                .contentType(ContentType)
                .status(DocumentStatus.UPLOADING)
                .fileSize(file.getSize())
                .createdAt(LocalDateTime.now())
                .build();

        DocumentMetaData saved=documentMetaDataRespository.save(documentMetaData);

        //parse the document
        List<Document> parsedDocuments = documentParserService.parse(file);
        //chunks created
        int chunksCreated = documentIngestionService.ingest(documentMetaData, parsedDocuments);

        return DocumentResponseDto.builder()
                .id(saved.getId())
                .fileName(saved.getFileName())
                .fileSize(saved.getFileSize())
                .status(saved.getStatus())
                .chunksCreated(chunksCreated)
                .message("Document uploaded successfully.")
                .build();

    }

    @Override
    public List<DocumentResponseDto> uploadMultipleDocuments(List<MultipartFile> files) {
        List<DocumentResponseDto> responseDtos =new ArrayList<>();

        for(MultipartFile file : files){
            DocumentResponseDto documentResponseDto = uploadDocument(file);
            responseDtos.add(documentResponseDto);
        }

        return responseDtos;
    }
}
