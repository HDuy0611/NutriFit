package com.example.nutrifit.models.dto;

public class AddNhatKyUongNuocRequest {
    private int idNguoiDung;
    private String ngayUong;
    private int soMl;

    public AddNhatKyUongNuocRequest(int idNguoiDung, String ngayUong, int soMl) {
        this.idNguoiDung = idNguoiDung;
        this.ngayUong = ngayUong;
        this.soMl = soMl;
    }
}
