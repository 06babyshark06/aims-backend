package com.group.four.aimsbackend.dto;

import jakarta.validation.constraints.NotBlank;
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
public class CDDTO extends ProductDTO {
    @NotBlank(message = "Artists are required")
    private String artists;

    @NotBlank(message = "Record label is required")
    private String recordLabel;

    @NotBlank(message = "Genre is required")
    private String genre;

    private List<TrackDTO> tracks;
    private LocalDate releaseDate;
}
