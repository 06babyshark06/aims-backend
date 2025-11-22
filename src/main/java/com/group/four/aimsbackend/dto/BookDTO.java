package com.group.four.aimsbackend.dto;

import com.group.four.aimsbackend.entity.Book;
import com.group.four.aimsbackend.entity.DVD;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO extends ProductDTO {
    @NotBlank(message = "Authors are required")
    private String authors;

    @NotNull(message = "Cover type is required")
    private Book.CoverType coverType;

    @NotBlank(message = "Publisher is required")
    private String publisher;

    @NotNull(message = "Publication date is required")
    private LocalDate publicationDate;

    private Integer numberOfPages;
    private String language;
    private String genre;
}

