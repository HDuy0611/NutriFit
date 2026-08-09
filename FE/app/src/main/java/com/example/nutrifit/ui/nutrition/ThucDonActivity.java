package com.example.nutrifit.ui.nutrition;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.NhatKyAnUongModel;
import com.example.nutrifit.models.dto.AddNhatKyAnUongRequest;
import com.example.nutrifit.models.dto.NhatKyAnUongResponse;
import com.example.nutrifit.ui.home.HomeActivity;
import com.example.nutrifit.ui.profile.HoSoActivity;
import com.example.nutrifit.ui.workout.BaiTapActivity;
import com.example.nutrifit.ui.workout.LichTapActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ThucDonActivity extends AppCompatActivity {

    // Tạm hardcode idNguoiDung = 1 (app chưa lưu session đăng nhập, giống ThemLichActivity/HoSoActivity)
    private static final int ID_NGUOI_DUNG = 1;

    // Mục tiêu dinh dưỡng mỗi ngày, dùng để tính % cho các thanh progress
    private static final int KCAL_TARGET = 2000;
    private static final float PROTEIN_TARGET_G = 120f;
    private static final float CARBS_TARGET_G = 250f;
    private static final float FAT_TARGET_G = 65f;

    // Bảng dinh dưỡng tạm thời cho các món gợi ý (app chưa nối API tra cứu món ăn ngoài)
    private static final Map<String, MonAn> BANG_DINH_DUONG = new LinkedHashMap<>();
    static {
        BANG_DINH_DUONG.put("Phở bò tái", new MonAn(450, 25, 55, 12));
        BANG_DINH_DUONG.put("Sinh tố bơ", new MonAn(300, 5, 30, 18));
        BANG_DINH_DUONG.put("Cơm ức gà luộc", new MonAn(400, 35, 45, 8));
        BANG_DINH_DUONG.put("Salad cá ngừ", new MonAn(320, 28, 15, 14));
        BANG_DINH_DUONG.put("Bún chả", new MonAn(480, 22, 60, 16));
        BANG_DINH_DUONG.put("Cơm tấm", new MonAn(550, 20, 70, 20));
        BANG_DINH_DUONG.put("Phở gà", new MonAn(420, 24, 50, 10));
    }

    private AutoCompleteTextView edtSearchFood;
    private LinearLayout containerMeals;
    private TextView tvEmptyMeals;
    private ProgressBar cpvCalorie, pbProtein, pbCarbs, pbFat;
    private TextView tvCalorieValue, tvProteinValue, tvCarbsValue, tvFatValue;
    private MaterialButton btnLuuThucDon;

    private String ngayHomNay = "";
    private final List<NhatKyAnUongModel> danhSachBuaAnHomNay = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thuc_don);

        TextView tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        if (tvToolbarTitle != null) {
            tvToolbarTitle.setText("Kế hoạch ăn uống"); // Đổi chữ theo từng trang
        }

        // TÚM CỔ CÁI AVATAR VÀ BẮT NÓ TÀNG HÌNH
        View layoutAvatarToolbar = findViewById(R.id.layoutAvatarToolbar);
        if (layoutAvatarToolbar != null) {
            layoutAvatarToolbar.setVisibility(View.GONE);
        }

        // Ngày hôm nay, format chuẩn YYYY-MM-DD để khớp C#
        Calendar calNow = Calendar.getInstance();
        ngayHomNay = String.format("%04d-%02d-%02d", calNow.get(Calendar.YEAR), calNow.get(Calendar.MONTH) + 1, calNow.get(Calendar.DAY_OF_MONTH));

        // Ánh xạ view dinh dưỡng
        cpvCalorie = findViewById(R.id.cpvCalorie);
        tvCalorieValue = findViewById(R.id.tvCalorieValue);
        pbProtein = findViewById(R.id.pbProtein);
        pbCarbs = findViewById(R.id.pbCarbs);
        pbFat = findViewById(R.id.pbFat);
        tvProteinValue = findViewById(R.id.tvProteinValue);
        tvCarbsValue = findViewById(R.id.tvCarbsValue);
        tvFatValue = findViewById(R.id.tvFatValue);
        containerMeals = findViewById(R.id.containerMeals);
        tvEmptyMeals = findViewById(R.id.tvEmptyMeals);

        // 1. Xử lý thanh tìm kiếm món ăn
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line,
                new ArrayList<>(BANG_DINH_DUONG.keySet()));

        edtSearchFood = findViewById(R.id.edtSearchFood);
        if (edtSearchFood != null) {
            edtSearchFood.setAdapter(adapter);
        }

        // 2. Nút lưu thực đơn: mở hộp thoại để xác nhận/chỉnh số liệu trước khi lưu
        btnLuuThucDon = findViewById(R.id.btnLuuThucDon);
        if (btnLuuThucDon != null) {
            btnLuuThucDon.setOnClickListener(v -> moDialogThemMonAn());
        }

        // 3. Xử lý Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_food);
            bottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_food) {
                    return true;
                } else if (itemId == R.id.nav_schedule) {
                    startActivity(new Intent(this, LichTapActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_workout) {
                    startActivity(new Intent(this, BaiTapActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(this, HoSoActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                }
                return false;
            });
        }
    }

    // Cứ hễ trang này hiện lên là load lại thực đơn hôm nay từ Server
    // (ăn theo đúng chiêu ONRESUME của LichTapActivity)
    @Override
    protected void onResume() {
        super.onResume();
        loadThucDonTuAPI();
    }

    // =====================================================================
    // GỌI API LẤY THỰC ĐƠN HÔM NAY CỦA NGƯỜI DÙNG
    // =====================================================================
    private void loadThucDonTuAPI() {
        ApiService apiService = RetrofitClient.getApiService();

        apiService.getNhatKyAnUongTheoNgay(ID_NGUOI_DUNG, ngayHomNay).enqueue(new Callback<NhatKyAnUongResponse>() {
            @Override
            public void onResponse(Call<NhatKyAnUongResponse> call, Response<NhatKyAnUongResponse> response) {
                danhSachBuaAnHomNay.clear();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()
                        && response.body().getData() != null) {
                    danhSachBuaAnHomNay.addAll(response.body().getData());
                }
                renderDanhSachMon();
            }

            @Override
            public void onFailure(Call<NhatKyAnUongResponse> call, Throwable t) {
                Toast.makeText(ThucDonActivity.this, "Lỗi kết nối Server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // =====================================================================
    // HỘP THOẠI THÊM MÓN ĂN: CHO PHÉP GÕ MÓN NGOÀI DANH SÁCH GỢI Ý,
    // HOẶC SỬA LẠI CALO/DƯỠNG CHẤT CỦA MÓN QUEN NẾU BỮA THỰC TẾ KHÁC ĐI
    // =====================================================================
    private void moDialogThemMonAn() {
        String tenMonGoiY = edtSearchFood.getText().toString().trim();
        if (tenMonGoiY.isEmpty()) {
            Toast.makeText(this, "Hãy nhập hoặc chọn tên món ăn trước đã!", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_them_mon_an, null);
        TextInputEditText edtTenMon = dialogView.findViewById(R.id.edtDialogTenMon);
        TextInputEditText edtCalo = dialogView.findViewById(R.id.edtDialogCalo);
        TextInputEditText edtProtein = dialogView.findViewById(R.id.edtDialogProtein);
        TextInputEditText edtCarbs = dialogView.findViewById(R.id.edtDialogCarbs);
        TextInputEditText edtFat = dialogView.findViewById(R.id.edtDialogFat);

        edtTenMon.setText(tenMonGoiY);

        // Nếu món có trong bảng gợi ý thì điền sẵn số liệu chuẩn, nhưng vẫn cho sửa tay
        MonAn goiY = timMonTrongBangGoiY(tenMonGoiY);
        if (goiY != null) {
            edtCalo.setText(String.valueOf(goiY.calo));
            edtProtein.setText(String.valueOf((int) goiY.protein));
            edtCarbs.setText(String.valueOf((int) goiY.carbs));
            edtFat.setText(String.valueOf((int) goiY.fat));
        }

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận món ăn")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String tenMon = edtTenMon.getText() != null ? edtTenMon.getText().toString().trim() : "";
                    String caloStr = edtCalo.getText() != null ? edtCalo.getText().toString().trim() : "";

                    if (tenMon.isEmpty()) {
                        Toast.makeText(this, "Hãy nhập tên món ăn!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (caloStr.isEmpty()) {
                        Toast.makeText(this, "Hãy nhập lượng calo!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int calo;
                    try {
                        calo = Integer.parseInt(caloStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Calo phải là số nguyên!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    float protein = parseFloatAnToan(edtProtein.getText());
                    float carbs = parseFloatAnToan(edtCarbs.getText());
                    float fat = parseFloatAnToan(edtFat.getText());

                    guiApiThemMon(tenMon, calo, protein, carbs, fat);
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private MonAn timMonTrongBangGoiY(String ten) {
        for (Map.Entry<String, MonAn> entry : BANG_DINH_DUONG.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(ten)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private float parseFloatAnToan(CharSequence cs) {
        if (cs == null) return 0f;
        String s = cs.toString().trim();
        if (s.isEmpty()) return 0f;
        try {
            return Float.parseFloat(s);
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    // =====================================================================
    // GỌI API THÊM MÓN ĂN VÀO NHẬT KÝ HÔM NAY
    // =====================================================================
    private void guiApiThemMon(String tenMon, int calo, float protein, float carbs, float fat) {
        String buaAnHienTai = xacDinhBuaAnHienTai();
        AddNhatKyAnUongRequest request = new AddNhatKyAnUongRequest(
                ID_NGUOI_DUNG, ngayHomNay, buaAnHienTai, tenMon, calo, protein, carbs, fat);

        btnLuuThucDon.setEnabled(false);
        ApiService apiService = RetrofitClient.getApiService();
        apiService.addNhatKyAnUong(request).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                btnLuuThucDon.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ThucDonActivity.this, "Đã lưu thực đơn thành công!", Toast.LENGTH_SHORT).show();
                    edtSearchFood.setText("");
                    loadThucDonTuAPI();
                } else {
                    try {
                        String errBody = response.errorBody() != null ? response.errorBody().string() : "Data rỗng";
                        Toast.makeText(ThucDonActivity.this, "Mã Lỗi " + response.code() + ": " + errBody, Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(ThucDonActivity.this, "Lỗi Server: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                btnLuuThucDon.setEnabled(true);
                Toast.makeText(ThucDonActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // =====================================================================
    // GỌI API XÓA MỘT MÓN KHỎI NHẬT KÝ
    // =====================================================================
    private void xoaMonAn(int id) {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.deleteNhatKyAnUong(id).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    loadThucDonTuAPI();
                } else {
                    Toast.makeText(ThucDonActivity.this, "Không xóa được món này", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(ThucDonActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // =====================================================================
    // VẼ LẠI DANH SÁCH MÓN ĂN + TÍNH LẠI TỔNG DINH DƯỠNG
    // =====================================================================
    private void renderDanhSachMon() {
        containerMeals.removeAllViews();

        if (danhSachBuaAnHomNay.isEmpty()) {
            tvEmptyMeals.setVisibility(View.VISIBLE);
        } else {
            tvEmptyMeals.setVisibility(View.GONE);
            LayoutInflater inflater = LayoutInflater.from(this);
            for (NhatKyAnUongModel mon : danhSachBuaAnHomNay) {
                View card = inflater.inflate(R.layout.item_thuc_don, containerMeals, false);

                TextView tvMealSlot = card.findViewById(R.id.tvMealSlot);
                TextView tvMealName = card.findViewById(R.id.tvMealName);
                TextView tvMealCalo = card.findViewById(R.id.tvMealCalo);
                TextView btnDeleteMeal = card.findViewById(R.id.btnDeleteMeal);

                tvMealSlot.setText(tenBuaAnHienThi(mon.getBuaAn()));
                tvMealName.setText(mon.getTenMonAn());
                tvMealCalo.setText(mon.getCaloThucTe() + " kcal");
                btnDeleteMeal.setOnClickListener(v -> xoaMonAn(mon.getId()));

                containerMeals.addView(card);
            }
        }

        capNhatTongDinhDuong();
    }

    private void capNhatTongDinhDuong() {
        int tongCalo = 0;
        float tongProtein = 0, tongCarbs = 0, tongFat = 0;
        for (NhatKyAnUongModel mon : danhSachBuaAnHomNay) {
            tongCalo += mon.getCaloThucTe();
            tongProtein += mon.getProtein();
            tongCarbs += mon.getCarbs();
            tongFat += mon.getFat();
        }

        tvCalorieValue.setText(String.valueOf(tongCalo));
        cpvCalorie.setProgress(Math.min(tongCalo, KCAL_TARGET));

        tvProteinValue.setText(Math.round(tongProtein) + "g");
        pbProtein.setProgress(Math.min(100, Math.round(tongProtein / PROTEIN_TARGET_G * 100)));

        tvCarbsValue.setText(Math.round(tongCarbs) + "g");
        pbCarbs.setProgress(Math.min(100, Math.round(tongCarbs / CARBS_TARGET_G * 100)));

        tvFatValue.setText(Math.round(tongFat) + "g");
        pbFat.setProgress(Math.min(100, Math.round(tongFat / FAT_TARGET_G * 100)));
    }

    // Xác định bữa ăn hiện tại theo giờ trong ngày
    private String xacDinhBuaAnHienTai() {
        int gio = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (gio < 10) return "Sáng";
        if (gio < 14) return "Trưa";
        if (gio < 18) return "Chiều";
        return "Tối";
    }

    private String tenBuaAnHienThi(String buaAn) {
        if (buaAn == null) return "Bữa ăn";
        switch (buaAn) {
            case "Sáng": return "Bữa sáng";
            case "Trưa": return "Bữa trưa";
            case "Chiều": return "Bữa chiều";
            case "Tối": return "Bữa tối";
            default: return buaAn;
        }
    }

    // Dữ liệu dinh dưỡng tạm cho món ăn gợi ý (calo, protein, carbs, fat)
    private static class MonAn {
        final int calo;
        final float protein, carbs, fat;

        MonAn(int calo, float protein, float carbs, float fat) {
            this.calo = calo;
            this.protein = protein;
            this.carbs = carbs;
            this.fat = fat;
        }
    }
}
