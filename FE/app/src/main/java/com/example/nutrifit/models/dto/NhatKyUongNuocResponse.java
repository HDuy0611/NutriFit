package com.example.nutrifit.models.dto;

import com.example.nutrifit.models.NhatKyUongNuocModel;

import java.util.List;

public class NhatKyUongNuocResponse {
    private boolean success;
    private List<NhatKyUongNuocModel> data;
    private String message;

    public boolean isSuccess() { return success; }
    public List<NhatKyUongNuocModel> getData() { return data; }
    public String getMessage() { return message; }
}
