package com.example.audiobooks.dto;

import com.example.audiobooks.entity.Audiobook;
import com.fasterxml.jackson.annotation.JsonProperty;

public class AudiobookDto {

    @JsonProperty("DT_RowId")
    private String dtRowId;

    private Long id;
    private String title;
    private String author;
    private String genre;
    private int durationMin;
    private double readOrder;
    private boolean pinned;

    public static AudiobookDto from(Audiobook a) {
        AudiobookDto dto = new AudiobookDto();
        dto.dtRowId     = String.valueOf(a.getId());
        dto.id          = a.getId();
        dto.title       = a.getTitle();
        dto.author      = a.getAuthor();
        dto.genre       = a.getGenre();
        dto.durationMin = a.getDurationMin();
        dto.readOrder   = a.getReadOrder();
        dto.pinned      = a.isPinned();
        return dto;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────

    public String getDtRowId() { return dtRowId; }
    public void setDtRowId(String dtRowId) { this.dtRowId = dtRowId; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getDurationMin() { return durationMin; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }

    public double getReadOrder() { return readOrder; }
    public void setReadOrder(double readOrder) { this.readOrder = readOrder; }

    public boolean isPinned() { return pinned; }
    public void setPinned(boolean pinned) { this.pinned = pinned; }
}
