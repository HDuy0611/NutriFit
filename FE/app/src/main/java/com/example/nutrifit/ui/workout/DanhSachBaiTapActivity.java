package com.example.nutrifit.ui.workout;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.BaiTap;
import com.example.nutrifit.models.dto.BaiTapResponse;
import com.example.nutrifit.ui.workout.adapters.BaiTapAdapter;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DanhSachBaiTapActivity extends AppCompatActivity {

    private RecyclerView rvDanhSachBaiTap;
    private BaiTapAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_danh_sach_bai_tap);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        rvDanhSachBaiTap = findViewById(R.id.rvDanhSachBaiTap);
        rvDanhSachBaiTap.setLayoutManager(new LinearLayoutManager(this));

        // Hứng từ khóa từ màn hình chính gửi qua
        String nhomCoDuocChon = getIntent().getStringExtra("NHOM_CO");

        // Gọi hàm lấy dữ liệu từ MySQL Local thông qua C#
        loadDataFromLocalApi(nhomCoDuocChon);
    }

    private void loadDataFromLocalApi(String nhomCo) {
        ApiService apiService = RetrofitClient.getApiService();

        apiService.getBaiTapByNhomCo(nhomCo).enqueue(new Callback<BaiTapResponse>() {
            @Override
            public void onResponse(Call<BaiTapResponse> call, Response<BaiTapResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        List<BaiTap> danhSach = response.body().getData();

                        if (danhSach != null && !danhSach.isEmpty()) {
                            adapter = new BaiTapAdapter(danhSach);
                            rvDanhSachBaiTap.setAdapter(adapter);
                        } else {
                            Toast.makeText(DanhSachBaiTapActivity.this, "Không tìm thấy bài tập nào!", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    Toast.makeText(DanhSachBaiTapActivity.this, "Lỗi kết nối Server C#", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BaiTapResponse> call, Throwable t) {
                Toast.makeText(DanhSachBaiTapActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}