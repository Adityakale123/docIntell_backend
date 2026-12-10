package com.docIntell.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchRequestDto {

    @NotBlank(message = "Query cannot be blank")
    private String Query;

    private UUID documentId;

    private Integer topK;

    private Double similaritySearch;

}
