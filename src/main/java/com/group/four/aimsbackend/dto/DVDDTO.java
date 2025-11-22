package com.group.four.aimsbackend.dto;

import com.group.four.aimsbackend.entity.DVD;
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
public class DVDDTO extends ProductDTO {
    @NotNull(message = "Disc type is required")
    private DVD.DiscType discType;

    @NotBlank(message = "Director is required")
    private String director;

    @NotNull(message = "Runtime is required")
    private Integer runtime;

    @NotBlank(message = "Studio is required")
    private String studio;

    @NotBlank(message = "Language is required")
    private String language;

    @NotBlank(message = "Subtitles are required")
    private String subtitles;

    private LocalDate releaseDate;
    private String genre;
}
