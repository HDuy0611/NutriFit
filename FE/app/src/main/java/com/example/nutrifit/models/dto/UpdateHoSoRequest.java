package com.example.nutrifit.models.dto;

public class UpdateHoSoRequest {
    private String hoTen;
    private String gioiTinh;
    private Float chieuCao;
    private Float canNang;
    private String mucTieu;

    public UpdateHoSoRequest(String hoTen, String gioiTinh, Float chieuCao, Float canNang, String mucTieu) {
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.chieuCao = chieuCao;
        this.canNang = canNang;
        this.mucTieu = mucTieu;
    }
}
