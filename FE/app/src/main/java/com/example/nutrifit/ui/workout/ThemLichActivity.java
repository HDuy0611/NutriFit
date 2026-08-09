package com.example.nutrifit.ui.workout;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.dto.AddLichTapRequest;
import com.example.nutrifit.models.BaiTap;
import com.example.nutrifit.models.dto.BaiTapResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ThemLichActivity extends AppCompatActivity {

    private AutoCompleteTextView spnNhomCo, spnChiTietBaiTap;
    private TextInputEditText edtNgayTap, edtThoiLuong; // edtThoiLuong giờ sẽ dùng để chứa Giờ Tập
    private MaterialButton btnLuuLichTap;
    private ImageView btnBack;

    // Biến toàn cục để hứng data
    private List<BaiTap> currentListBaiTap = new ArrayList<>();
    private int selectedIdBaiTap = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_lich);

        // Ánh xạ ID
        btnBack = findViewById(R.id.btnBack);
        spnNhomCo = findViewById(R.id.spnNhomCo);
        spnChiTietBaiTap = findViewById(R.id.spnChiTietBaiTap);
        edtNgayTap = findViewById(R.id.edtNgayTap);
        edtThoiLuong = findViewById(R.id.edtThoiLuong);
        btnLuuLichTap = findViewById(R.id.btnLuuLichTap);
        btnBack.setOnClickListener(v -> finish());

        // 1. SETUP NHÓM CƠ
        String[] danhSachNhomCo = {"Ngực", "Bụng", "Tay", "Vai", "Chân", "Mông", "Cardio"};
        ArrayAdapter<String> adapterNhomCo = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, danhSachNhomCo);
        spnNhomCo.setAdapter(adapterNhomCo);

        spnNhomCo.setOnItemClickListener((parent, view, position, id) -> {
            String nhomCoDuocChon = danhSachNhomCo[position];
            spnChiTietBaiTap.setText("", false);
            selectedIdBaiTap = -1; // Reset lại ID bài tập
            loadBaiTapTuDatabase(nhomCoDuocChon);
        });

        // 2. SETUP LẤY ID BÀI TẬP KHI USER CHỌN TỪ DROPDOWN
        spnChiTietBaiTap.setOnItemClickListener((parent, view, position, id) -> {
            String tenBaiDuocChon = (String) parent.getItemAtPosition(position);
            // Lục lọi trong list lấy ra đúng cái ID của bài tập này
            for (BaiTap bai : currentListBaiTap) {
                if (bai.getTenBaiTap().equals(tenBaiDuocChon)) {
                    // FIX LỖI Ở ĐÂY NÈ: Ép cái ID (dù là String hay Int) về số nguyên chuẩn xác!
                    selectedIdBaiTap = Integer.parseInt(String.valueOf(bai.getId()));
                    break;
                }
            }
        });

        // 3. XỬ LÝ CHỌN NGÀY TẬP (ÉP CHUẨN YYYY-MM-DD)
        edtNgayTap.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view1, selectedYear, selectedMonth, selectedDay) -> {
                        // Ép thành chuỗi 2026-07-17 cho C# nó hiểu
                        String selectedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                        edtNgayTap.setText(selectedDate);
                    },
                    calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });

        // 4. XỬ LÝ CHỌN GIỜ TẬP (BẬT ĐỒNG HỒ)
        edtThoiLuong.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            TimePickerDialog timeDialog = new TimePickerDialog(
                    this,
                    (view, hourOfDay, minute) -> {
                        // Ép thành chuỗi 06:30 hoặc 17:30
                        String timeStr = String.format("%02d:%02d", hourOfDay, minute);
                        edtThoiLuong.setText(timeStr);
                    },
                    c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true); // true là xài 24h
            timeDialog.show();
        });

        // 5. GỌI API POST XUỐNG C# ĐỂ LƯU VÀO DB
        btnLuuLichTap.setOnClickListener(v -> {
            String nhomCo = spnNhomCo.getText().toString();
            String baiTap = spnChiTietBaiTap.getText().toString();
            String ngayTap = edtNgayTap.getText().toString();
            String gioTap = edtThoiLuong.getText().toString();

            if (nhomCo.isEmpty() || baiTap.isEmpty() || ngayTap.isEmpty() || gioTap.isEmpty() || selectedIdBaiTap == -1) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tạo Request gửi lên mạng (Tạm hardcode idNguoiDung = 1)
            AddLichTapRequest request = new AddLichTapRequest(1, ngayTap, selectedIdBaiTap, gioTap, "Tự tập qua app");

            ApiService apiService = RetrofitClient.getApiService();
            apiService.addLichTap(request).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(ThemLichActivity.this, "Đã lưu lịch tập!", Toast.LENGTH_SHORT).show();
                        finish(); // Đóng trang, văng về trang Lịch Tập
                    } else {
                        // NÂNG CẤP MẮT THẦN: In ra cả mã code (400, 500) để biết ai đang chặn m
                        try {
                            String errBody = response.errorBody() != null ? response.errorBody().string() : "Data rỗng";
                            Toast.makeText(ThemLichActivity.this, "Mã Lỗi " + response.code() + ": " + errBody, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Toast.makeText(ThemLichActivity.this, "Lỗi Server: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    Toast.makeText(ThemLichActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    // HÀM KÉO DATA BÀI TẬP BỎ VÀO DROPDOWN VÀ LƯU LIST
    private void loadBaiTapTuDatabase(String nhomCo) {
        ApiService apiService = RetrofitClient.getApiService();

        apiService.getBaiTapByNhomCo(nhomCo).enqueue(new Callback<BaiTapResponse>() {
            @Override
            public void onResponse(Call<BaiTapResponse> call, Response<BaiTapResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<BaiTap> danhSach = response.body().getData();

                    if (danhSach != null && !danhSach.isEmpty()) {
                        // Lưu trữ list thật vào biến toàn cục để lát lấy ID
                        currentListBaiTap = danhSach;

                        List<String> tenBaiTapList = new ArrayList<>();
                        for (BaiTap bai : danhSach) {
                            tenBaiTapList.add(bai.getTenBaiTap());
                        }

                        ArrayAdapter<String> adapterChiTiet = new ArrayAdapter<>(ThemLichActivity.this, android.R.layout.simple_dropdown_item_1line, tenBaiTapList);
                        spnChiTietBaiTap.setAdapter(adapterChiTiet);
                    } else {
                        Toast.makeText(ThemLichActivity.this, "Trống trơn, không có bài nào!", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<BaiTapResponse> call, Throwable t) {
                Toast.makeText(ThemLichActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}