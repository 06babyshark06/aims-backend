package com.group.four.aimsbackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "newspapers")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Newspaper extends Product {

    @Column(name = "editor_in_chief", nullable = false)
    private String editorInChief;

    @Column(nullable = false)
    private String publisher;

    @Column(name = "publication_date", nullable = false)
    private LocalDate publicationDate;

    // Optional fields
    @Column(name = "issue_number")
    private String issueNumber;

    @Column(name = "publication_frequency")
    private String publicationFrequency; // e.g., "Daily", "Weekly", "Monthly"

    private String issn;

    private String language;

    @Column(columnDefinition = "TEXT")
    private String sections; // Comma-separated list: politics, business, sports, culture
}
