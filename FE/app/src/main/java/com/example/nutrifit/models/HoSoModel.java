package com.example.nutrifit.models;

import com.google.gson.annotations.SerializedName;

public class HoSoModel {

    // Ánh xạ chính xác từng chữ cái từ C# JSON nhả ra
    @SerializedName("IdTaiKhoan")
    private int idTaiKhoan;

    @SerializedName("TenDangNhap")
    private String tenDangNhap;

    @SerializedName("Email")
    private String email;

    @SerializedName("HoTen")
    private String hoTen;

    @SerializedName("GioiTinh")
    private String gioiTinh;

    @SerializedName("ChieuCao")
    private Float chieuCao;

    @SerializedName("CanNang")
    private Float canNang;

    @SerializedName("MucTieu")
    private String mucTieu;

    @SerializedName("AnhDaiDien")
    private String anhDaiDien;

    // Getters
    public int getIdTaiKhoan() { return idTaiKhoan; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getEmail() { return email; }
    public String getHoTen() { return hoTen; }
    public String getGioiTinh() { return gioiTinh; }
    public Float getChieuCao() { return chieuCao; }
    public Float getCanNang() { return canNang; }
    public String getMucTieu() { return mucTieu; }
    public String getAnhDaiDien() { return anhDaiDien; }
}
