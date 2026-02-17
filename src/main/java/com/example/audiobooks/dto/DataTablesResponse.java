package com.example.audiobooks.dto;

import java.util.List;

public class DataTablesResponse {

    private List<AudiobookDto> data;
    private String error;

    public DataTablesResponse(List<AudiobookDto> data) {
        this.data = data;
    }

    public DataTablesResponse(String error) {
        this.error = error;
    }

    public List<AudiobookDto> getData() { return data; }
    public void setData(List<AudiobookDto> data) { this.data = data; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
