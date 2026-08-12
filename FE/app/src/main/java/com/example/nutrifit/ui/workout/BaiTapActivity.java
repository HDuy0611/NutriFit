package com.example.nutrifit.ui.workout;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.nutrifit.R;
import com.example.nutrifit.ui.profile.HoSoActivity;
import com.example.nutrifit.ui.nutrition.ThucDonActivity;
import com.example.nutrifit.ui.home.HomeActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BaiTapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bai_tap);

        TextView tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        if (tvToolbarTitle != null) {
            tvToolbarTitle.setText("Danh sách các bài tập"); // Đổi chữ theo từng trang
        }

        // TÚM CỔ CÁI AVATAR VÀ BẮT NÓ TÀNG HÌNH
        View layoutAvatarToolbar = findViewById(R.id.layoutAvatarToolbar);
        if (layoutAvatarToolbar != null) {
            // Lệnh GONE sẽ giấu tịt cái avatar đi và xóa luôn khoảng trống của nó
            layoutAvatarToolbar.setVisibility(View.GONE);
        }

        // KẾT NỐI VỚI MÀN HÌNH DANH SÁCH BÀI TẬP
        // Hàng 1
        findViewById(R.id.cardCoNguc).setOnClickListener(v -> moDanhSachBaiTap("Ngực"));
        findViewById(R.id.cardCoBung).setOnClickListener(v -> moDanhSachBaiTap("Bụng"));

        // Hàng 2
        findViewById(R.id.cardCoTay).setOnClickListener(v -> moDanhSachBaiTap("Tay"));
        findViewById(R.id.cardCoVai).setOnClickListener(v -> moDanhSachBaiTap("Vai"));

        // Hàng 3
        findViewById(R.id.cardCoChan).setOnClickListener(v -> moDanhSachBaiTap("Chân"));
        findViewById(R.id.cardCoMong).setOnClickListener(v -> moDanhSachBaiTap("Mông"));

        // Hàng 4
        findViewById(R.id.cardCardio).setOnClickListener(v -> moDanhSachBaiTap("Cardio"));

        // XỬ LÝ THANH ĐIỀU HƯỚNG
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_workout);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_food) {
                startActivity(new Intent(this, ThucDonActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_schedule) {
                startActivity(new Intent(this, LichTapActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_workout) {
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, HoSoActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }

    // Hàm gọi chuyển trang và kẹp theo từ khóa nhóm cơ
    private void moDanhSachBaiTap(String nhomCo) {
        Intent intent = new Intent(this, DanhSachBaiTapActivity.class);
        intent.putExtra("NHOM_CO", nhomCo);
        startActivity(intent);
    }
}