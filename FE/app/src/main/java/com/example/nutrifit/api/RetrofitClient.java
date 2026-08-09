package com.example.nutrifit.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // Thay CỔNG_PORT bằng port http chạy API C# của m (Xem trong file launchSettings.json của C#)
    private static final String BASE_URL = "http://10.0.2.2:5104/api/";

    // Gốc server KHÔNG có "api/" ở cuối, dùng để ráp link ảnh (VD: ảnh đại diện) do C# trả về dạng "/avatars/xxx.jpg"
    public static final String SERVER_ROOT = "http://10.0.2.2:5104";

    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}
