package com.docIntell.backend.controller;

import com.docIntell.backend.dto.ApiResponse;
import com.docIntell.backend.dto.DocumentMetadataDto;
import com.docIntell.backend.dto.DocumentResponseDto;
import com.docIntell.backend.entity.User;
import com.docIntell.backend.service.DocumentService;
import com.docIntell.backend.service.intefaces.DocumentServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentServiceInterface documentService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<?>> uploadDocument(@RequestParam("file") MultipartFile file, Authentication authentication) {

        User user = (User) authentication.getPrincipal();
        DocumentResponseDto documentResponseDto = this.documentService.uploadDocument(file,user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<DocumentResponseDto>builder()
                        .success(true)
                        .message("Document uploaded successfully.")
                        .data(documentResponseDto)
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }

    @PostMapping(value = "/upload-multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload multiple documents",
            description = "Uploads multiple documents and returns their metadata.")
    public ResponseEntity<ApiResponse<List<DocumentResponseDto>>> uploadMultiple(@RequestParam("files") List<MultipartFile> files,Authentication authentication) {
        User user = (User) authentication.getPrincipal();
            List<DocumentResponseDto> responseDtos=documentService.uploadMultipleDocuments(files,user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<List<DocumentResponseDto>>builder()
                        .success(true)
                        .message("Documents uploaded successfully.")
                        .data(responseDtos)
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<DocumentMetadataDto>>> getAllDocuments() {
        List<DocumentMetadataDto> responseDtos=documentService.getAllDocuments();
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.<List<DocumentMetadataDto>>builder()
                        .success(true)
                        .message("Documents retrieved successfully.")
                        .data(responseDtos)
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentMetadataDto>> getDocumentById(@PathVariable UUID id) {

        DocumentMetadataDto responseDto=documentService.getDocumentById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.<DocumentMetadataDto>builder()
                        .success(true)
                        .message("Document retrieved successfully.")
                        .data(responseDto)
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable UUID id) {
        documentService.deleteDocument(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>builder()
                        .success(true)
                        .message("Document deleted successfully.")
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponse<List<DocumentMetadataDto>>> getAllDocumentsForUser(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<DocumentMetadataDto> responseDtos=documentService.getAllDocumentsforUser(user);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.<List<DocumentMetadataDto>>builder()
                        .success(true)
                        .message("Documents retrieved successfully.")
                        .data(responseDtos)
                        .timestamp(java.time.LocalDateTime.now())
                        .build());
    }

}
