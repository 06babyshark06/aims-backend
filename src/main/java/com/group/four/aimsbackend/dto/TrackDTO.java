package com.group.four.aimsbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrackDTO {
    private Long id;

    @NotBlank(message = "Track title is required")
    private String title;

    @NotNull(message = "Track length is required")
    private Integer length;

    @NotNull(message = "Track number is required")
    private Integer trackNumber;
}
