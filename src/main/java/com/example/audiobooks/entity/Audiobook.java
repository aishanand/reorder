package com.example.audiobooks.entity;


import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "audiobook")
public class Audiobook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private String genre;

    @Column(name = "duration_min", nullable = false)
    private int durationMin;

    @Column(name = "read_order", nullable = false)
    private double readOrder;

    @Column(nullable = false)
    private boolean pinned = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ── Getters & Setters ─────────────────────────────────────────────────


    public Long getId() {

        return id;
    }


    public void setId(Long id) {

        this.id = id;
    }


    public String getTitle() {

        return title;
    }


    public void setTitle(String title) {

        this.title = title;
    }


    public String getAuthor() {

        return author;
    }


    public void setAuthor(String author) {

        this.author = author;
    }


    public String getGenre() {

        return genre;
    }


    public void setGenre(String genre) {

        this.genre = genre;
    }


    public int getDurationMin() {

        return durationMin;
    }


    public void setDurationMin(int durationMin) {

        this.durationMin = durationMin;
    }


    public double getReadOrder() {

        return readOrder;
    }


    public void setReadOrder(double readOrder) {

        this.readOrder = readOrder;
    }


    public boolean isPinned() {

        return pinned;
    }


    public void setPinned(boolean pinned) {

        this.pinned = pinned;
    }


    public LocalDateTime getCreatedAt() {

        return createdAt;
    }


    public void setCreatedAt(LocalDateTime createdAt) {

        this.createdAt = createdAt;
    }
}
