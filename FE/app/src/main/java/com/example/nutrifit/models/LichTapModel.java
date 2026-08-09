package com.example.nutrifit.models;

import com.google.gson.annotations.SerializedName;

public class LichTapModel {

    // Ánh xạ chính xác từng chữ cái từ C# JSON nhả ra
    @SerializedName("IdChiTiet")
    private int idChiTiet;

    @SerializedName("GioTap")
    private String gioTap;

    @SerializedName("TenBaiTap")
    private String tenBaiTap;

    @SerializedName("MoTa")
    private String moTa;

    // Getters
    public int getIdChiTiet() { return idChiTiet; }
    public String getGioTap() { return gioTap; }
    public String getTenBaiTap() { return tenBaiTap; }
    public String getMoTa() { return moTa; }
}