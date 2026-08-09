package com.example.nutrifit.models.dto;

public class AddLichTapRequest {
    private int idNguoiDung;
    private String ngayTap;
    private int idBaiTap;
    private String gioTap;
    private String ghiChu;

    public AddLichTapRequest(int idNguoiDung, String ngayTap, int idBaiTap, String gioTap, String ghiChu) {
        this.idNguoiDung = idNguoiDung;
        this.ngayTap = ngayTap;
        this.idBaiTap = idBaiTap;
        this.gioTap = gioTap;
        this.ghiChu = ghiChu;
    }
}