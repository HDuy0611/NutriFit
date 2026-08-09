package com.example.nutrifit.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.dto.AuthResponse;
import com.example.nutrifit.models.dto.RegisterRequest;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DangKyActivity extends AppCompatActivity {

    // Khai báo View
    private TextInputEditText etRegUsername, etRegEmail, etRegPhone, etRegPassword, etRegConfirmPassword;
    private TextInputLayout layoutRegUsername, layoutRegEmail, layoutRegPhone;
    private Button btnRegister;
    private TextView tvGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dang_ky);

        // Ánh xạ View (TextInputEditText)
        etRegUsername = findViewById(R.id.etRegUsername);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPhone = findViewById(R.id.etRegPhone);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegConfirmPassword = findViewById(R.id.etRegConfirmPassword);

        // Ánh xạ Layout (Dùng để bôi đỏ viền)
        layoutRegUsername = findViewById(R.id.layoutRegUsername);
        layoutRegEmail = findViewById(R.id.layoutRegEmail);
        layoutRegPhone = findViewById(R.id.layoutRegPhone);

        btnRegister = findViewById(R.id.btnRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        // Xử lý nút Đăng ký
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Xóa viền đỏ cũ mỗi lần bấm nút
                layoutRegUsername.setError(null);
                layoutRegEmail.setError(null);
                layoutRegPhone.setError(null);

                String user = etRegUsername.getText().toString().trim();
                String email = etRegEmail.getText().toString().trim();
                String phone = etRegPhone.getText().toString().trim();
                String pass = etRegPassword.getText().toString().trim();
                String confirmPass = etRegConfirmPassword.getText().toString().trim();

                // Kiểm tra rỗng
                if (TextUtils.isEmpty(user) || TextUtils.isEmpty(email) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(pass)) {
                    Toast.makeText(DangKyActivity.this, "Vui lòng điền đủ thông tin!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!pass.equals(confirmPass)) {
                    Toast.makeText(DangKyActivity.this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Gọi API
                RegisterRequest request = new RegisterRequest(user, email, phone, pass);
                ApiService apiService = RetrofitClient.getApiService();

                apiService.registerUser(request).enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(DangKyActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            // XỬ LÝ LỖI: Lấy JSON từ C# để bôi đỏ đúng ô
                            try {
                                if (response.errorBody() != null) {
                                    String errorString = response.errorBody().string();
                                    JSONObject jsonObject = new JSONObject(errorString);

                                    boolean dupUser = jsonObject.optBoolean("duplicateUser", false);
                                    boolean dupEmail = jsonObject.optBoolean("duplicateEmail", false);
                                    boolean dupPhone = jsonObject.optBoolean("duplicatePhone", false);

                                    if (dupUser) layoutRegUsername.setError("Tên đăng nhập đã tồn tại!");
                                    if (dupEmail) layoutRegEmail.setError("Email đã tồn tại!");
                                    if (dupPhone) layoutRegPhone.setError("Số điện thoại đã tồn tại!");
                                }
                            } catch (Exception e) {
                                Toast.makeText(DangKyActivity.this, "Có lỗi xảy ra, vui lòng thử lại!", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<AuthResponse> call, Throwable t) {
                        Toast.makeText(DangKyActivity.this, "Lỗi máy chủ: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // Nút quay về
        tvGoToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}