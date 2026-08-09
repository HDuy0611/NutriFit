package com.example.nutrifit.models;

import com.google.gson.annotations.SerializedName;

public class BaiTap {

    @SerializedName(value = "id", alternate = {"id_bai_tap"})
    private String id;

    @SerializedName(value = "ten_bai_tap", alternate = {"name"})
    private String tenBaiTap;

    // BẮT CÁ HAI TAY CHO PHẦN MÔ TẢ/TÁC DỤNG
    @SerializedName(value = "mo_ta", alternate = {"description"})
    private String moTa;

    @SerializedName(value = "nhom_co", alternate = {"bodyPart", "target"})
    private String nhomCo;

    @SerializedName(value = "hinh_anh_url", alternate = {"gifUrl"})
    private String hinhAnhUrl;

    // Các hàm Getter và Setter
    public String getId() { return id; }
    public String getTenBaiTap() { return tenBaiTap; }
    public String getMoTa() { return moTa; } // Dùng hàm này để lấy mô tả tiếng Việt
    public String getNhomCo() { return nhomCo; }
    public String getHinhAnhUrl() { return hinhAnhUrl; }
}