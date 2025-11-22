package com.group.four.aimsbackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cds")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class CD extends Product {

    @Column(nullable = false)
    private String artists; // Comma-separated list of artists

    @Column(name = "record_label", nullable = false)
    private String recordLabel;

    @Column(nullable = false)
    private String genre;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "cd_id")
    private List<Track> tracks = new ArrayList<>();

    // Optional fields
    @Column(name = "release_date")
    private LocalDate releaseDate;

    // Helper methods
    public void addTrack(Track track) {
        tracks.add(track);
    }

    public void removeTrack(Track track) {
        tracks.remove(track);
    }
}