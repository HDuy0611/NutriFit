package com.example.nutrifit.models.dto;
import com.example.nutrifit.models.LichTapModel;

import java.util.List;

public class LichTapResponse {
    private boolean success;
    private List<LichTapModel> data;
    private String message;

    public boolean isSuccess() { return success; }
    public List<LichTapModel> getData() { return data; }
    public String getMessage() { return message; }
}