package com.example.nutrifit.models;

import com.google.gson.annotations.SerializedName;

public class NhatKyAnUongModel {

    @SerializedName("Id")
    private int id;

    @SerializedName("BuaAn")
    private String buaAn;

    @SerializedName("TenMonAn")
    private String tenMonAn;

    @SerializedName("CaloThucTe")
    private int caloThucTe;

    @SerializedName("Protein")
    private float protein;

    @SerializedName("Carbs")
    private float carbs;

    @SerializedName("Fat")
    private float fat;

    public int getId() { return id; }
    public String getBuaAn() { return buaAn; }
    public String getTenMonAn() { return tenMonAn; }
    public int getCaloThucTe() { return caloThucTe; }
    public float getProtein() { return protein; }
    public float getCarbs() { return carbs; }
    public float getFat() { return fat; }
}
