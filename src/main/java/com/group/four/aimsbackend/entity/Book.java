package com.group.four.aimsbackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "books")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Book extends Product {

    @Column(nullable = false)
    private String authors; // Comma-separated list of authors

    @Enumerated(EnumType.STRING)
    @Column(name = "cover_type", nullable = false)
    private CoverType coverType;

    @Column(nullable = false)
    private String publisher;

    @Column(name = "publication_date", nullable = false)
    private LocalDate publicationDate;

    // Optional fields
    @Column(name = "number_of_pages")
    private Integer numberOfPages;

    private String language;

    private String genre;

    public enum CoverType {
        PAPERBACK,
        HARDCOVER
    }
}