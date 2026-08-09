package com.example.nutrifit.models.dto;

import com.example.nutrifit.models.HoSoModel;

public class HoSoResponse {
    private boolean success;
    private HoSoModel data;
    private String message;

    public boolean isSuccess() { return success; }
    public HoSoModel getData() { return data; }
    public String getMessage() { return message; }
}
