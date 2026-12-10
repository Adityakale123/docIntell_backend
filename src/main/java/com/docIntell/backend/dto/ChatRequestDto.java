package com.docIntell.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatRequestDto {

    @NotBlank(message = "Question cannot be blank")
    private String question;

    private UUID documentId;
    private Integer topK;
    private Double minSimilarityScore;
    private String conversationId;
}
