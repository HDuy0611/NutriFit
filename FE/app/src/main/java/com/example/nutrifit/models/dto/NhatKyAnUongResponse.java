package com.example.nutrifit.models.dto;

import com.example.nutrifit.models.NhatKyAnUongModel;

import java.util.List;

public class NhatKyAnUongResponse {
    private boolean success;
    private List<NhatKyAnUongModel> data;
    private String message;

    public boolean isSuccess() { return success; }
    public List<NhatKyAnUongModel> getData() { return data; }
    public String getMessage() { return message; }
}
