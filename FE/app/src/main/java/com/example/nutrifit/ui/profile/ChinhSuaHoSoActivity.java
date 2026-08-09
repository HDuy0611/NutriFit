package com.example.nutrifit.ui.profile;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.dto.UpdateHoSoRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChinhSuaHoSoActivity extends AppCompatActivity {

    public static final String EXTRA_HO_TEN = "extra_ho_ten";
    public static final String EXTRA_GIOI_TINH = "extra_gioi_tinh";
    public static final String EXTRA_CHIEU_CAO = "extra_chieu_cao";
    public static final String EXTRA_CAN_NANG = "extra_can_nang";
    public static final String EXTRA_MUC_TIEU = "extra_muc_tieu";

    // Tạm hardcode idTaiKhoan = 1 (app chưa lưu session đăng nhập, giống ThemLichActivity)
    private static final int ID_TAI_KHOAN = 1;

    private TextInputEditText edtHoTen, edtChieuCao, edtCanNang;
    private AutoCompleteTextView spnGioiTinh, spnMucTieu;
    private MaterialButton btnLuuHoSo;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chinh_sua_ho_so);

        btnBack = findViewById(R.id.btnBack);
        edtHoTen = findViewById(R.id.edtHoTen);
        spnGioiTinh = findViewById(R.id.spnGioiTinh);
        edtChieuCao = findViewById(R.id.edtChieuCao);
        edtCanNang = findViewById(R.id.edtCanNang);
        spnMucTieu = findViewById(R.id.spnMucTieu);
        btnLuuHoSo = findViewById(R.id.btnLuuHoSo);

        btnBack.setOnClickListener(v -> finish());

        // SETUP DROPDOWN GIỚI TÍNH
        String[] danhSachGioiTinh = {"Nam", "Nữ", "Khác"};
        spnGioiTinh.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, danhSachGioiTinh));

        // SETUP DROPDOWN MỤC TIÊU
        String[] danhSachMucTieu = {"Tăng cơ", "Giảm cân", "Duy trì vóc dáng"};
        spnMucTieu.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, danhSachMucTieu));

        dienDuLieuCoSan();

        btnLuuHoSo.setOnClickListener(v -> luuHoSo());
    }

    // ĐIỀN SẴN FORM BẰNG DATA HỒ SƠ HIỆN TẠI (TRUYỀN QUA TỪ HoSoActivity)
    private void dienDuLieuCoSan() {
        Bundle extras = getIntent().getExtras();
        if (extras == null) return;

        edtHoTen.setText(extras.getString(EXTRA_HO_TEN, ""));
        spnGioiTinh.setText(extras.getString(EXTRA_GIOI_TINH, ""), false);
        spnMucTieu.setText(extras.getString(EXTRA_MUC_TIEU, ""), false);

        if (extras.containsKey(EXTRA_CHIEU_CAO)) {
            edtChieuCao.setText(String.valueOf(extras.getFloat(EXTRA_CHIEU_CAO)));
        }
        if (extras.containsKey(EXTRA_CAN_NANG)) {
            edtCanNang.setText(String.valueOf(extras.getFloat(EXTRA_CAN_NANG)));
        }
    }

    // GỌI API PUT LƯU HỒ SƠ XUỐNG C#
    private void luuHoSo() {
        String hoTen = edtHoTen.getText().toString().trim();
        String gioiTinh = spnGioiTinh.getText().toString().trim();
        String mucTieu = spnMucTieu.getText().toString().trim();
        String chieuCaoStr = edtChieuCao.getText().toString().trim();
        String canNangStr = edtCanNang.getText().toString().trim();

        if (hoTen.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập họ tên!", Toast.LENGTH_SHORT).show();
            return;
        }

        Float chieuCao = chieuCaoStr.isEmpty() ? null : Float.valueOf(chieuCaoStr);
        Float canNang = canNangStr.isEmpty() ? null : Float.valueOf(canNangStr);

        UpdateHoSoRequest request = new UpdateHoSoRequest(hoTen, gioiTinh, chieuCao, canNang, mucTieu);

        ApiService apiService = RetrofitClient.getApiService();
        apiService.updateHoSo(ID_TAI_KHOAN, request).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ChinhSuaHoSoActivity.this, "Đã lưu hồ sơ!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    try {
                        String errBody = response.errorBody() != null ? response.errorBody().string() : "Data rỗng";
                        Toast.makeText(ChinhSuaHoSoActivity.this, "Mã Lỗi " + response.code() + ": " + errBody, Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(ChinhSuaHoSoActivity.this, "Lỗi Server: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(ChinhSuaHoSoActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
