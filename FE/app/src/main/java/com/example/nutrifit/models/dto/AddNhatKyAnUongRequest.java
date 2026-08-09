package com.example.nutrifit.models.dto;

public class AddNhatKyAnUongRequest {
    private int idNguoiDung;
    private String ngayAn;
    private String buaAn;
    private String tenMonAn;
    private int caloThucTe;
    private float protein;
    private float carbs;
    private float fat;

    public AddNhatKyAnUongRequest(int idNguoiDung, String ngayAn, String buaAn, String tenMonAn,
                                   int caloThucTe, float protein, float carbs, float fat) {
        this.idNguoiDung = idNguoiDung;
        this.ngayAn = ngayAn;
        this.buaAn = buaAn;
        this.tenMonAn = tenMonAn;
        this.caloThucTe = caloThucTe;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }
}
