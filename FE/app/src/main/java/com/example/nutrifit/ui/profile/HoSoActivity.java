package com.example.nutrifit.ui.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

// Import thư viện thanh điều hướng
import com.bumptech.glide.Glide;
import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.HoSoModel;
import com.example.nutrifit.models.dto.HoSoResponse;
import com.example.nutrifit.ui.auth.LoginActivity;
import com.example.nutrifit.ui.nutrition.ThucDonActivity;
import com.example.nutrifit.ui.home.HomeActivity;
import com.example.nutrifit.ui.workout.BaiTapActivity;
import com.example.nutrifit.ui.workout.LichTapActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.gson.JsonObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HoSoActivity extends AppCompatActivity {

    // Tạm hardcode idTaiKhoan = 1 (app chưa lưu session đăng nhập, giống ThemLichActivity)
    private static final int ID_TAI_KHOAN = 1;

    private TextView tvHoTen, tvEmail;
    private ImageView imgAvatar;
    private HoSoModel hoSoHienTai;

    // Bộ chọn ảnh từ thư viện (Photo Picker của Android - không cần xin quyền)
    private final ActivityResultLauncher<PickVisualMediaRequest> pickAnhLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    uploadAnhDaiDien(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ho_so);

        tvHoTen = findViewById(R.id.tvHoTen);
        tvEmail = findViewById(R.id.tvEmail);
        imgAvatar = findViewById(R.id.imgAvatar);
        CardView cardAvatar = findViewById(R.id.cardAvatar);

        TextView rowThongTinCaNhan = findViewById(R.id.rowThongTinCaNhan);
        TextView rowChinhSuaMucTieu = findViewById(R.id.rowChinhSuaMucTieu);
        MaterialButton btnDangXuat = findViewById(R.id.btnDangXuat);

        cardAvatar.setOnClickListener(v -> pickAnhLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));

        rowThongTinCaNhan.setOnClickListener(v -> moChinhSuaHoSo());
        rowChinhSuaMucTieu.setOnClickListener(v -> moChinhSuaHoSo());

        btnDangXuat.setOnClickListener(v -> {
            Intent intent = new Intent(HoSoActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // =================================================================
        // XỬ LÝ THANH ĐIỀU HƯỚNG DƯỚI ĐÁY (BOTTOM NAVIGATION)
        // =================================================================
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        // Bắt buộc sáng icon "Hồ sơ" khi ở trang này
        bottomNav.setSelectedItemId(R.id.nav_profile);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(HoSoActivity.this, HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            else if (itemId == R.id.nav_food) {
                startActivity(new Intent(HoSoActivity.this, ThucDonActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            else if (itemId == R.id.nav_schedule) {
                startActivity(new Intent(HoSoActivity.this, LichTapActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            else if (itemId == R.id.nav_workout) {
                startActivity(new Intent(HoSoActivity.this, BaiTapActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            else if (itemId == R.id.nav_profile) {
                // Đang ở trang Hồ sơ rồi -> Không làm gì cả
                return true;
            }

            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load lại mỗi khi quay về trang này (VD: sau khi lưu chỉnh sửa) để hiển thị data mới nhất
        taiHoSo();
    }

    // HÀM GỌI API LẤY HỒ SƠ VÀ ĐỔ RA GIAO DIỆN
    private void taiHoSo() {
        ApiService apiService = RetrofitClient.getApiService();

        apiService.getHoSo(ID_TAI_KHOAN).enqueue(new Callback<HoSoResponse>() {
            @Override
            public void onResponse(Call<HoSoResponse> call, Response<HoSoResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    HoSoModel hoSo = response.body().getData();
                    hoSoHienTai = hoSo;

                    // Ưu tiên hiển thị họ tên đã khai trong hồ sơ, chưa có thì tạm dùng tên đăng nhập
                    String tenHienThi = hoSo.getHoTen() != null && !hoSo.getHoTen().isEmpty()
                            ? hoSo.getHoTen() : hoSo.getTenDangNhap();
                    tvHoTen.setText(tenHienThi);
                    tvEmail.setText(hoSo.getEmail());

                    if (hoSo.getAnhDaiDien() != null && !hoSo.getAnhDaiDien().isEmpty()) {
                        Glide.with(HoSoActivity.this)
                                .load(RetrofitClient.SERVER_ROOT + hoSo.getAnhDaiDien())
                                .placeholder(R.drawable.ic_person)
                                .error(R.drawable.ic_person)
                                .circleCrop()
                                .into(imgAvatar);
                    }
                } else {
                    Toast.makeText(HoSoActivity.this, "Không tải được hồ sơ!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<HoSoResponse> call, Throwable t) {
                Toast.makeText(HoSoActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ĐỌC ẢNH USER VỪA CHỌN (Uri content://...) THÀNH MẢNG BYTE RỒI UPLOAD LÊN C#
    private void uploadAnhDaiDien(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                Toast.makeText(this, "Không đọc được ảnh đã chọn!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Đọc hết InputStream ra mảng byte (không dùng readAllBytes() vì minSdk chưa hỗ trợ)
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int soByteDoc;
            while ((soByteDoc = inputStream.read(chunk)) != -1) {
                buffer.write(chunk, 0, soByteDoc);
            }
            inputStream.close();

            String mimeType = getContentResolver().getType(uri);
            if (mimeType == null) mimeType = "image/jpeg";

            RequestBody requestBody = RequestBody.create(MediaType.parse(mimeType), buffer.toByteArray());
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", "avatar.jpg", requestBody);

            ApiService apiService = RetrofitClient.getApiService();
            apiService.uploadAvatar(ID_TAI_KHOAN, filePart).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(HoSoActivity.this, "Đã cập nhật ảnh đại diện!", Toast.LENGTH_SHORT).show();
                        taiHoSo(); // Load lại để hiển thị ảnh mới
                    } else {
                        Toast.makeText(HoSoActivity.this, "Lỗi khi upload ảnh: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    Toast.makeText(HoSoActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } catch (IOException e) {
            Toast.makeText(this, "Lỗi khi đọc ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // MỞ TRANG CHỈNH SỬA, TRUYỀN THEO DATA ĐANG CÓ ĐỂ ĐIỀN SẴN FORM
    private void moChinhSuaHoSo() {
        Intent intent = new Intent(HoSoActivity.this, ChinhSuaHoSoActivity.class);
        if (hoSoHienTai != null) {
            intent.putExtra(ChinhSuaHoSoActivity.EXTRA_HO_TEN, hoSoHienTai.getHoTen());
            intent.putExtra(ChinhSuaHoSoActivity.EXTRA_GIOI_TINH, hoSoHienTai.getGioiTinh());
            if (hoSoHienTai.getChieuCao() != null) {
                intent.putExtra(ChinhSuaHoSoActivity.EXTRA_CHIEU_CAO, hoSoHienTai.getChieuCao());
            }
            if (hoSoHienTai.getCanNang() != null) {
                intent.putExtra(ChinhSuaHoSoActivity.EXTRA_CAN_NANG, hoSoHienTai.getCanNang());
            }
            intent.putExtra(ChinhSuaHoSoActivity.EXTRA_MUC_TIEU, hoSoHienTai.getMucTieu());
        }
        startActivity(intent);
    }
}