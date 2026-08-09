package com.example.nutrifit.models.dto;

public class RegisterRequest {
    private String tenDangNhap;
    private String email;
    private String soDienThoai;
    private String matKhau;

    public RegisterRequest(String tenDangNhap, String email, String soDienThoai, String matKhau) {
        this.tenDangNhap = tenDangNhap;
        this.email = email;
        this.soDienThoai = soDienThoai;
        this.matKhau = matKhau;
    }
}