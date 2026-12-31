package com.docIntell.backend.service;

import com.docIntell.backend.dto.DocumentMetadataDto;
import com.docIntell.backend.entity.DocumentStatus;
import com.docIntell.backend.dto.DocumentResponseDto;
import com.docIntell.backend.entity.DocumentMetaData;
import com.docIntell.backend.entity.User;
import com.docIntell.backend.exception.DocumentProcessException;
import com.docIntell.backend.exception.ResourceNotFoundException;
import com.docIntell.backend.repository.DocumentMetaDataRespository;
import com.docIntell.backend.service.intefaces.DocumentServiceInterface;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentMetadata;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService implements DocumentServiceInterface {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentMetaDataRespository documentMetaDataRespository ;
    private final JdbcTemplate jdbcTemplate;
    private final DocumentParserService documentParserService;
    private final DocumentIngestionService documentIngestionService;
    private final ModelMapper modelMapper;

    @Override
    public DocumentResponseDto uploadDocument(MultipartFile file, User user) {

        String FileName=file.getName()!=null ? file.getOriginalFilename() : "Document";

        String ContentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        DocumentMetaData documentMetaData = DocumentMetaData
                .builder()
                .fileName(FileName)
                .contentType(ContentType)
                .status(DocumentStatus.UPLOADING)
                .fileSize(file.getSize())
                .createdAt(LocalDateTime.now())
                .user(user)
                .build();

        DocumentMetaData saved=documentMetaDataRespository.save(documentMetaData);
        List<Document> parsedDocuments =null;
        int chunksCreated =0;

        try {
            //parse the document
          parsedDocuments = documentParserService.parse(file);
            //chunks created
            chunksCreated = documentIngestionService.ingest(documentMetaData, parsedDocuments);
        } catch (DocumentProcessException e) {
            documentMetaDataRespository.delete(documentMetaData);
            throw e;
        }

        return DocumentResponseDto.builder()
                .id(saved.getId())
                .fileName(saved.getFileName())
                .fileSize(saved.getFileSize())
                .status(saved.getStatus())
                .chunksCreated(chunksCreated)
                .message("Document uploaded successfully.")
                .userId(user.getId())
                .build();

    }

    @Override
    public List<DocumentResponseDto> uploadMultipleDocuments(List<MultipartFile> files,User user) {
        List<DocumentResponseDto> responseDtos =new ArrayList<>();

        for(MultipartFile file : files){
            DocumentResponseDto documentResponseDto = uploadDocument(file,user);
            responseDtos.add(documentResponseDto);
        }

        return responseDtos;
    }

    @Override
    public List<DocumentMetadataDto> getAllDocuments() {
      List<DocumentMetaData> allDocuments= documentMetaDataRespository.findAllByOrderByCreatedAtDesc();

     return allDocuments.stream()
              .map(documentMetaData -> modelMapper.map(documentMetaData, DocumentMetadataDto.class))
              .toList();
    }



    @Override
    public DocumentMetadataDto getDocumentById(UUID id) {

       DocumentMetaData documentMetaData= documentMetaDataRespository.findById(id).orElseThrow(()->new ResourceNotFoundException("Document with given id is not present"));
        return modelMapper.map(documentMetaData, DocumentMetadataDto.class);
    }

    @Override
    public void deleteDocument(UUID id) {
        DocumentMetaData documentMetaData= documentMetaDataRespository.findById(id).orElseThrow(()->new ResourceNotFoundException("Document with given id is not present"));

        try {
            String deleteVectorSql = "DELETE FROM vector_store WHERE metadata->>'documentId' = ?";
            int deletedCount = jdbcTemplate.update(deleteVectorSql,id.toString());
            log.info("Deleted {} records", deletedCount);
        } catch (Exception e) {
            log.warn("could not delete vector store records for documentId {}: {}", id, e.getMessage());
        }
    }

    @Override
    public List<DocumentMetadataDto> getAllDocumentsforUser(User user) {
        List<DocumentMetaData> Documents= documentMetaDataRespository.findByUserOrderByCreatedAtDesc(user);

        return Documents.stream()
                .map(documentMetaData -> modelMapper.map(documentMetaData, DocumentMetadataDto.class))
                .toList();
    }
}
