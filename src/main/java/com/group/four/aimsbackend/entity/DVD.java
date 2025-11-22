package com.group.four.aimsbackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "dvds")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class DVD extends Product {

    @Enumerated(EnumType.STRING)
    @Column(name = "disc_type", nullable = false)
    private DiscType discType;

    @Column(nullable = false)
    private String director;

    @Column(nullable = false)
    private Integer runtime; // Runtime in minutes

    @Column(nullable = false)
    private String studio;

    @Column(nullable = false)
    private String language;

    @Column(nullable = false)
    private String subtitles; // Comma-separated list of subtitle languages

    // Optional fields
    @Column(name = "release_date")
    private LocalDate releaseDate;

    private String genre;

    public enum DiscType {
        BLURAY,
        HD_DVD
    }

    public String getFormattedRuntime() {
        int hours = runtime / 60;
        int minutes = runtime % 60;
        return String.format("%dh %02dm", hours, minutes);
    }
}