package com.example.nutrifit.models.dto;
import com.example.nutrifit.models.BaiTap;

import java.util.List;

public class BaiTapResponse {
    private boolean success;
    private String message;
    private List<BaiTap> data;

    public boolean isSuccess() { return success; }
    public List<BaiTap> getData() { return data; }
}