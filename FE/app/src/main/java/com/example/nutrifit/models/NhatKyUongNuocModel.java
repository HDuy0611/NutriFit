package com.example.nutrifit.models;

import com.google.gson.annotations.SerializedName;

public class NhatKyUongNuocModel {

    @SerializedName("Id")
    private int id;

    @SerializedName("SoMl")
    private int soMl;

    public int getId() { return id; }
    public int getSoMl() { return soMl; }
}
