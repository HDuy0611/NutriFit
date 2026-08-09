package com.example.nutrifit.api;

import com.example.nutrifit.models.dto.AddLichTapRequest;
import com.example.nutrifit.models.dto.AddNhatKyAnUongRequest;
import com.example.nutrifit.models.dto.AddNhatKyUongNuocRequest;
import com.example.nutrifit.models.dto.AuthResponse;
import com.example.nutrifit.models.dto.BaiTapResponse;
import com.example.nutrifit.models.dto.GoogleLoginRequest;
import com.example.nutrifit.models.dto.HoSoResponse;
import com.example.nutrifit.models.dto.LichTapResponse;
import com.example.nutrifit.models.dto.LoginRequest;
import com.example.nutrifit.models.dto.NhatKyAnUongResponse;
import com.example.nutrifit.models.dto.NhatKyUongNuocResponse;
import com.example.nutrifit.models.dto.RegisterRequest;
import com.example.nutrifit.models.dto.UpdateHoSoRequest;
import com.google.gson.JsonObject;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;


public interface ApiService {
    @POST("auth/login") // Khớp với [HttpPost("login")] bên C#
    Call<AuthResponse> loginUser(@Body LoginRequest request);

    @POST("auth/google") // C# hôm bữa t đặt đường dẫn này
    Call<AuthResponse> loginGoogle(@Body GoogleLoginRequest request);

    @POST("auth/register")
    Call<AuthResponse> registerUser(@Body RegisterRequest request);

    @GET("BaiTap/filter")
    Call<BaiTapResponse> getBaiTapByNhomCo(@Query("nhomco") String nhomCo);

    @GET("LichTap/get-by-date")
    Call<LichTapResponse> getLichTapTheoNgay(@Query("idNguoiDung") int idNguoiDung, @Query("ngay") String ngay);

    @POST("lichtap/add")
    Call<JsonObject> addLichTap(@Body AddLichTapRequest request);

    @DELETE("LichTap/delete/{id}")
    Call<com.google.gson.JsonObject> deleteLichTap(@retrofit2.http.Path("id") int idChiTiet);

    @GET("HoSo/{idTaiKhoan}")
    Call<HoSoResponse> getHoSo(@Path("idTaiKhoan") int idTaiKhoan);

    @PUT("HoSo/{idTaiKhoan}")
    Call<JsonObject> updateHoSo(@Path("idTaiKhoan") int idTaiKhoan, @Body UpdateHoSoRequest request);

    @Multipart
    @POST("HoSo/{idTaiKhoan}/avatar")
    Call<JsonObject> uploadAvatar(@Path("idTaiKhoan") int idTaiKhoan, @Part MultipartBody.Part file);

    @GET("NhatKyAnUong/get-by-date")
    Call<NhatKyAnUongResponse> getNhatKyAnUongTheoNgay(@Query("idNguoiDung") int idNguoiDung, @Query("ngay") String ngay);

    @POST("NhatKyAnUong/add")
    Call<JsonObject> addNhatKyAnUong(@Body AddNhatKyAnUongRequest request);

    @DELETE("NhatKyAnUong/delete/{id}")
    Call<JsonObject> deleteNhatKyAnUong(@Path("id") int id);

    @POST("NhatKyUongNuoc/add")
    Call<JsonObject> addNhatKyUongNuoc(@Body AddNhatKyUongNuocRequest request);

    @GET("NhatKyUongNuoc/get-by-date")
    Call<NhatKyUongNuocResponse> getNhatKyUongNuocTheoNgay(@Query("idNguoiDung") int idNguoiDung, @Query("ngay") String ngay);

    @DELETE("NhatKyUongNuoc/reset")
    Call<JsonObject> resetNhatKyUongNuoc(@Query("idNguoiDung") int idNguoiDung, @Query("ngay") String ngay);

}
