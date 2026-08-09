package com.example.nutrifit.ui.workout;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide; // GỌI LẠI THẰNG GLIDE VÀO ĐÂY
import com.example.nutrifit.R;

public class ChiTietBaiTapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chi_tiet_bai_tap);

        // Lùi giao diện né tai thỏ
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            if (v != null) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            }
            return insets;
        });

        // 1. Ánh xạ các thành phần giao diện (Thêm lại cái imgGif)
        ImageView btnBack = findViewById(R.id.btnBackChiTiet);
        ImageView imgGif = findViewById(R.id.imgGifChiTiet); // ÁNH XẠ KHUNG ẢNH
        TextView tvTen = findViewById(R.id.tvTenChiTiet);
        TextView tvNhomCo = findViewById(R.id.tvNhomCoChiTiet);
        TextView tvMoTa = findViewById(R.id.tvMoTaChiTiet);

        // 2. Xử lý nút Back
        btnBack.setOnClickListener(v -> finish());

        // 3. Hứng dữ liệu từ Adapter gửi sang
        String tenBai = getIntent().getStringExtra("TEN");
        String nhomCo = getIntent().getStringExtra("CO");
        String moTa = getIntent().getStringExtra("MOTA");
        String urlGif = getIntent().getStringExtra("URL"); // HỨNG LINK ẢNH TỪ MYSQL

        // 4. Đổ dữ liệu chữ lên màn hình
        tvTen.setText(tenBai != null ? tenBai : "Đang cập nhật...");
        tvNhomCo.setText("Nhóm cơ tác động: " + (nhomCo != null ? nhomCo : "..."));

        if (moTa != null && !moTa.isEmpty()) {
            tvMoTa.setText(moTa);
        } else {
            tvMoTa.setText("Không có hướng dẫn chi tiết cho bài tập này.");
        }

        // 5. Bật Glide load ảnh GIF trực diện lên app
        if (urlGif != null && !urlGif.isEmpty()) {
            Glide.with(this)
                    .load(urlGif)
                    .placeholder(R.drawable.ic_fitness) // Ảnh chờ xoay xoay
                    .error(R.drawable.ic_fitness)       // Ảnh báo lỗi nếu link đứt
                    .into(imgGif);
        }
    }
}