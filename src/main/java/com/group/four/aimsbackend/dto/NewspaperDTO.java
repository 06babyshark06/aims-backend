package com.group.four.aimsbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class NewspaperDTO extends ProductDTO {
    @NotBlank(message = "Editor-in-chief is required")
    private String editorInChief;

    @NotBlank(message = "Publisher is required")
    private String publisher;

    @NotNull(message = "Publication date is required")
    private LocalDate publicationDate;

    private String issueNumber;
    private String publicationFrequency;
    private String issn;
    private String language;
    private String sections;
}
