package com.example.nutrifit.ui.workout;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.LichTapModel;
import com.example.nutrifit.models.dto.LichTapResponse;
import com.example.nutrifit.ui.profile.HoSoActivity;
import com.example.nutrifit.ui.nutrition.ThucDonActivity;
import com.example.nutrifit.ui.home.HomeActivity;
import com.example.nutrifit.ui.workout.adapters.LichTapAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LichTapActivity extends AppCompatActivity {

    private RecyclerView rcvDanhSachLichTap;
    private LichTapAdapter lichTapAdapter;
    private List<LichTapModel> mListLichTap;
    private CardView[] cards = new CardView[7];
    private TextView[] tvNgays = new TextView[7];
    private TextView[] tvThus = new TextView[7];
    private String[] listDates = new String[7];

    private String selectedDateStr = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lich_tap);

        // 1. SETUP UI CƠ BẢN (Toolbar, Text Tháng Năm)
        TextView tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        if (tvToolbarTitle != null) tvToolbarTitle.setText("Lịch tập luyện");
        View layoutAvatarToolbar = findViewById(R.id.layoutAvatarToolbar);
        if (layoutAvatarToolbar != null) layoutAvatarToolbar.setVisibility(View.GONE);

        TextView tvThangNam = findViewById(R.id.tvThangNam);
        if (tvThangNam != null) {
            Calendar cal = Calendar.getInstance();
            tvThangNam.setText("Tháng " + (cal.get(Calendar.MONTH) + 1) + ", " + cal.get(Calendar.YEAR));
        }

        // 2. SETUP RECYCLERVIEW (Chỉ setup khung, data để onResume lo)
        rcvDanhSachLichTap = findViewById(R.id.rcvDanhSachLichTap);
        mListLichTap = new ArrayList<>();
        lichTapAdapter = new LichTapAdapter(mListLichTap);
        rcvDanhSachLichTap.setLayoutManager(new LinearLayoutManager(this));
        rcvDanhSachLichTap.setAdapter(lichTapAdapter);

        // 3. SETUP LỊCH 7 NGÀY (CÓ CLICK)
        setupRealtimeCalendar();

        // 4. NÚT THÊM LỊCH VÀ ĐIỀU HƯỚNG
        View btnThemLichTapBottom = findViewById(R.id.btnThemLich);
        if (btnThemLichTapBottom != null) {
            btnThemLichTapBottom.setOnClickListener(v -> {
                startActivity(new Intent(this, ThemLichActivity.class));
            });
        }
        setupBottomNav();
    }

    // TUYỆT CHIÊU ONRESUME: TỰ ĐỘNG LOAD LẠI DATA SAU KHI THÊM LỊCH XONG
    @Override
    protected void onResume() {
        super.onResume();
        // Cứ hễ trang này hiện lên là gọi API lấy đúng data của ngày đang chọn
        if (!selectedDateStr.isEmpty()) {
            loadLichTapTuAPI(selectedDateStr);
        }
    }

    // SETUP LỊCH VÀ XỬ LÝ CLICK
    private void setupRealtimeCalendar() {
        cards[0] = findViewById(R.id.cardT2); cards[1] = findViewById(R.id.cardT3); cards[2] = findViewById(R.id.cardT4);
        cards[3] = findViewById(R.id.cardT5); cards[4] = findViewById(R.id.cardT6); cards[5] = findViewById(R.id.cardT7);
        cards[6] = findViewById(R.id.cardCN);

        tvNgays[0] = findViewById(R.id.tvNgayT2); tvNgays[1] = findViewById(R.id.tvNgayT3); tvNgays[2] = findViewById(R.id.tvNgayT4);
        tvNgays[3] = findViewById(R.id.tvNgayT5); tvNgays[4] = findViewById(R.id.tvNgayT6); tvNgays[5] = findViewById(R.id.tvNgayT7);
        tvNgays[6] = findViewById(R.id.tvNgayCN);

        tvThus[0] = findViewById(R.id.tvThuT2); tvThus[1] = findViewById(R.id.tvThuT3); tvThus[2] = findViewById(R.id.tvThuT4);
        tvThus[3] = findViewById(R.id.tvThuT5); tvThus[4] = findViewById(R.id.tvThuT6); tvThus[5] = findViewById(R.id.tvThuT7);
        tvThus[6] = findViewById(R.id.tvThuCN);

        Calendar calendar = Calendar.getInstance();
        int todayDate = calendar.get(Calendar.DAY_OF_MONTH);

        // Ngày mặc định lúc mở app lên là HÔM NAY
        selectedDateStr = String.format("%04d-%02d-%02d", calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, todayDate);

        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); // Lùi về đầu tuần

        for (int i = 0; i < 7; i++) {
            int currentDay = calendar.get(Calendar.DAY_OF_MONTH);
            int mMonth = calendar.get(Calendar.MONTH) + 1;
            int mYear = calendar.get(Calendar.YEAR);

            // Format chuẩn YYYY-MM-DD để nhét mảng
            String loopDateStr = String.format("%04d-%02d-%02d", mYear, mMonth, currentDay);
            listDates[i] = loopDateStr;

            if (tvNgays[i] != null) tvNgays[i].setText(String.valueOf(currentDay));

            // Bắt sự kiện CLICK cho từng ô Lịch
            final int index = i;
            if (cards[i] != null) {
                cards[i].setOnClickListener(v -> {
                    // Đổi màu UI
                    updateCalendarUI(index);
                    // Cập nhật ngày đang chọn
                    selectedDateStr = listDates[index];
                    // Chọc DB lấy data ngày đó
                    loadLichTapTuAPI(selectedDateStr);
                });
            }

            // Tự động bôi đen ô HÔM NAY lúc mới mở app
            if (currentDay == todayDate) {
                updateCalendarUI(i);
            }
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    // Hàm đổi màu thẻ Lịch khi bấm
    private void updateCalendarUI(int selectedIndex) {
        for (int i = 0; i < 7; i++) {
            if (cards[i] != null) {
                if (i == selectedIndex) {
                    cards[i].setCardBackgroundColor(Color.parseColor("#2E7D32")); // Xanh
                    tvNgays[i].setTextColor(Color.WHITE);
                    tvThus[i].setTextColor(Color.parseColor("#A7F3D0"));
                } else {
                    cards[i].setCardBackgroundColor(Color.parseColor("#F4F4F6")); // Xám nhạt
                    tvNgays[i].setTextColor(Color.parseColor("#111827"));
                    tvThus[i].setTextColor(Color.parseColor("#6B7280"));
                }
            }
        }
    }

    // =====================================================================
    // HÀM GỌI API THEO NGÀY
    // =====================================================================
    private void loadLichTapTuAPI(String dateQuery) {
        ApiService apiService = RetrofitClient.getApiService();

        // Truyền ngày vào (VD: 2026-07-17)
        apiService.getLichTapTheoNgay(1, dateQuery).enqueue(new Callback<LichTapResponse>() {
            @Override
            public void onResponse(Call<LichTapResponse> call, Response<LichTapResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    mListLichTap.clear();
                    mListLichTap.addAll(response.body().getData());
                    lichTapAdapter.notifyDataSetChanged();
                } else {
                    // Xóa trắng list nếu ngày đó trống
                    mListLichTap.clear();
                    lichTapAdapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<LichTapResponse> call, Throwable t) {
                Toast.makeText(LichTapActivity.this, "Lỗi kết nối Server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // (T dời cục setup tab xuống đây cho code ở trên gọn gàng dễ đọc)
    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_schedule);
            bottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    overridePendingTransition(0, 0); finish(); return true;
                } else if (itemId == R.id.nav_food) {
                    startActivity(new Intent(this, ThucDonActivity.class));
                    overridePendingTransition(0, 0); finish(); return true;
                } else if (itemId == R.id.nav_schedule) { return true;
                } else if (itemId == R.id.nav_workout) {
                    startActivity(new Intent(this, BaiTapActivity.class));
                    overridePendingTransition(0, 0); finish(); return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(this, HoSoActivity.class));
                    overridePendingTransition(0, 0); finish(); return true;
                }
                return false;
            });
        }
    }
}