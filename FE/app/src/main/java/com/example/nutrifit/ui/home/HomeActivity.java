package com.example.nutrifit.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.NhatKyAnUongModel;
import com.example.nutrifit.models.NhatKyUongNuocModel;
import com.example.nutrifit.models.dto.AddNhatKyUongNuocRequest;
import com.example.nutrifit.models.dto.NhatKyAnUongResponse;
import com.example.nutrifit.models.dto.NhatKyUongNuocResponse;
import com.example.nutrifit.ui.workout.BaiTapActivity;
import com.example.nutrifit.ui.profile.HoSoActivity;
import com.example.nutrifit.ui.workout.LichTapActivity;
import com.example.nutrifit.ui.nutrition.ThucDonActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    // Tạm hardcode idNguoiDung = 1, đồng bộ với ThucDonActivity (app chưa có session đăng nhập)
    private static final int ID_NGUOI_DUNG = 1;

    private TextView tvCaloHomNay;
    private TextView tvNuocHomNay;
    private int tongMlHomNayCache = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvCaloHomNay = findViewById(R.id.tvCaloHomNay);
        tvNuocHomNay = findViewById(R.id.tvNuocHomNay);

        // =================================================================
        // 0. XỬ LÝ TOOLBAR DÙNG CHUNG (ĐÃ THÊM TEXTVIEW CHO M NÈ)
        // =================================================================
        TextView tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        if (tvToolbarTitle != null) {
            tvToolbarTitle.setText("Trang chủ"); // Hoặc đổi thành "NutriFit" tùy ý m
        }

        // Gọi cái Avatar mới trong Toolbar thay cho cái cũ
        View layoutAvatarToolbar = findViewById(R.id.layoutAvatarToolbar);
        if (layoutAvatarToolbar != null) {
            layoutAvatarToolbar.setVisibility(View.VISIBLE); // Đảm bảo Avatar luôn hiện ở Home
            layoutAvatarToolbar.setOnClickListener(v -> {
                startActivity(new Intent(HomeActivity.this, HoSoActivity.class));
            });
        }

        // =================================================================
        // PHẦN 1: XỬ LÝ 4 NÚT TO Ở GIỮA MÀN HÌNH (CARDVIEW)
        // =================================================================
        CardView cardThucDon = findViewById(R.id.cardThucDon);
        CardView cardBaiTap = findViewById(R.id.cardBaiTap);
        CardView cardLichTap = findViewById(R.id.cardLichTap);
        CardView cardHoSo = findViewById(R.id.cardHoSo);

        cardThucDon.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, ThucDonActivity.class)));
        cardBaiTap.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, BaiTapActivity.class)));
        cardLichTap.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, LichTapActivity.class)));
        cardHoSo.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, HoSoActivity.class)));

        // =================================================================
        // XỬ LÝ NÚT THÊM BỮA ĂN VÀ UỐNG NƯỚC
        // =================================================================
        MaterialButton btnThemBuaAn = findViewById(R.id.btnThemBuaAn);
        MaterialButton btnUongNuoc = findViewById(R.id.btnUongNuoc);

        btnThemBuaAn.setOnClickListener(v -> {
            // Tạm thời cho nhảy qua trang Thực Đơn để người dùng chọn món
            startActivity(new Intent(HomeActivity.this, ThucDonActivity.class));
        });

        btnUongNuoc.setOnClickListener(v -> moDialogUongNuoc());

        // =================================================================
        // PHẦN 2: XỬ LÝ THANH ĐIỀU HƯỚNG Ở DƯỚI ĐÁY (BOTTOM NAVIGATION)
        // =================================================================
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            // Sáng icon "Trang chủ"
            bottomNav.setSelectedItemId(R.id.nav_home);

            // Bắt sự kiện bấm icon dưới đáy
            bottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    // Đang ở Trang chủ rồi thì không làm gì cả
                    return true;
                }
                else if (itemId == R.id.nav_food) {
                    startActivity(new Intent(HomeActivity.this, ThucDonActivity.class));
                    overridePendingTransition(0, 0);
                    finish(); // Thêm finish() giải phóng RAM
                    return true;
                }
                else if (itemId == R.id.nav_schedule) {
                    startActivity(new Intent(HomeActivity.this, LichTapActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                }
                else if (itemId == R.id.nav_workout) {
                    startActivity(new Intent(HomeActivity.this, BaiTapActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                }
                else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(HomeActivity.this, HoSoActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    // Mỗi lần quay về Trang chủ (VD: sau khi thêm món ở Thực đơn) thì load lại calo + nước mới nhất
    @Override
    protected void onResume() {
        super.onResume();
        loadCaloHomNayTuAPI();
        loadNuocHomNayTuAPI();
    }

    private String ngayHomNay() {
        Calendar calNow = Calendar.getInstance();
        return String.format("%04d-%02d-%02d",
                calNow.get(Calendar.YEAR), calNow.get(Calendar.MONTH) + 1, calNow.get(Calendar.DAY_OF_MONTH));
    }

    private void loadCaloHomNayTuAPI() {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.getNhatKyAnUongTheoNgay(ID_NGUOI_DUNG, ngayHomNay()).enqueue(new Callback<NhatKyAnUongResponse>() {
            @Override
            public void onResponse(Call<NhatKyAnUongResponse> call, Response<NhatKyAnUongResponse> response) {
                int tongCalo = 0;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getData() != null) {
                    for (NhatKyAnUongModel mon : response.body().getData()) {
                        tongCalo += mon.getCaloThucTe();
                    }
                }
                if (tvCaloHomNay != null) {
                    tvCaloHomNay.setText(String.format(Locale.US, "%,d", tongCalo));
                }
            }

            @Override
            public void onFailure(Call<NhatKyAnUongResponse> call, Throwable t) {
                // Lỗi mạng thì cứ để nguyên số cũ trên màn hình, khỏi làm phiền người dùng ở Trang chủ
            }
        });
    }

    private void loadNuocHomNayTuAPI() {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.getNhatKyUongNuocTheoNgay(ID_NGUOI_DUNG, ngayHomNay()).enqueue(new Callback<NhatKyUongNuocResponse>() {
            @Override
            public void onResponse(Call<NhatKyUongNuocResponse> call, Response<NhatKyUongNuocResponse> response) {
                int tongMl = 0;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getData() != null) {
                    for (NhatKyUongNuocModel nuoc : response.body().getData()) {
                        tongMl += nuoc.getSoMl();
                    }
                }
                tongMlHomNayCache = tongMl;
                if (tvNuocHomNay != null) {
                    tvNuocHomNay.setText(String.format(Locale.US, "%,d", tongMl));
                }
            }

            @Override
            public void onFailure(Call<NhatKyUongNuocResponse> call, Throwable t) {
                // Lỗi mạng thì cứ để nguyên số cũ trên màn hình, khỏi làm phiền người dùng ở Trang chủ
            }
        });
    }

    // Uống nước chỉ cần nhập số ml, không cần chọn loại.
    // Dưới ô nhập ml có hiện tổng ml nước hôm nay + nút X để reset về 0.
    private void moDialogUongNuoc() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_them_nuoc, null);
        TextInputEditText edtSoMl = dialogView.findViewById(R.id.edtDialogSoMl);
        TextInputEditText edtDialogTongNuoc = dialogView.findViewById(R.id.edtDialogTongNuoc);
        View btnDialogResetNuoc = dialogView.findViewById(R.id.btnDialogResetNuoc);

        edtSoMl.setText("250");
        edtDialogTongNuoc.setText(String.format(Locale.US, "%,d", tongMlHomNayCache) + "ml");

        btnDialogResetNuoc.setOnClickListener(v -> guiApiResetNuoc(edtDialogTongNuoc));

        new AlertDialog.Builder(this)
                .setTitle("Thêm nước uống")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String soMlStr = edtSoMl.getText() != null ? edtSoMl.getText().toString().trim() : "";
                    if (soMlStr.isEmpty()) {
                        Toast.makeText(this, "Hãy nhập số ml nước!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int soMl;
                    try {
                        soMl = Integer.parseInt(soMlStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Số ml phải là số nguyên!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    guiApiThemNuoc(soMl);
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void guiApiThemNuoc(int soMl) {
        AddNhatKyUongNuocRequest request = new AddNhatKyUongNuocRequest(ID_NGUOI_DUNG, ngayHomNay(), soMl);

        ApiService apiService = RetrofitClient.getApiService();
        apiService.addNhatKyUongNuoc(request).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(HomeActivity.this, "Đã thêm " + soMl + "ml nước! Cố lên nhé!", Toast.LENGTH_SHORT).show();
                    loadNuocHomNayTuAPI();
                } else {
                    Toast.makeText(HomeActivity.this, "Lỗi lưu nước: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // Bấm nút X trong dialog để reset nước uống hôm nay về 0 (xóa hết lượt đã ghi trong ngày)
    private void guiApiResetNuoc(TextInputEditText edtDialogTongNuoc) {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.resetNhatKyUongNuoc(ID_NGUOI_DUNG, ngayHomNay()).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tongMlHomNayCache = 0;
                    edtDialogTongNuoc.setText("0ml");
                    if (tvNuocHomNay != null) {
                        tvNuocHomNay.setText("0");
                    }
                } else {
                    Toast.makeText(HomeActivity.this, "Lỗi reset nước: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}