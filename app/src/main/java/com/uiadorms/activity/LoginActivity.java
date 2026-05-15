package com.uiadorms.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.uiadorms.R;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.TaiKhoan;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText edtSdt, edtMatKhau;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. KIỂM TRA LỊCH SỬ ĐĂNG NHẬP
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);

        // ĐÃ SỬA: "maTK" thành "MaTK"
        int savedMaTK = pref.getInt("MaTK", 0);

        // ĐÃ SỬA: "maTK" thành "MaTK"
        if (pref.contains("MaTK") && savedMaTK != 0) {
            String savedRole = pref.getString("vaiTro", "USER");
            int maPhong = pref.getInt("maPhong", 0);
            Log.d("LOGIN_DEBUG", "Auto-login với MaTK: " + savedMaTK);
            dieuHuongTheoQuyen(savedRole, maPhong);
            return;
        } else {
            // Xóa sạch rác/dữ liệu lỗi cũ nếu có để bắt đăng nhập lại từ đầu
            pref.edit().clear().apply();
        }

        setContentView(R.layout.activity_login);

        edtSdt = findViewById(R.id.edt_sdt);
        edtMatKhau = findViewById(R.id.edt_matkhau);
        btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> xuLyDangNhap());
    }

    private void xuLyDangNhap() {
        String sdt = edtSdt.getText().toString().trim();
        String pass = edtMatKhau.getText().toString().trim();

        if (sdt.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitClient.getApiService().login(sdt, pass).enqueue(new Callback<TaiKhoan>() {
            @Override
            public void onResponse(Call<TaiKhoan> call, Response<TaiKhoan> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TaiKhoan tk = response.body();

                    // Lấy các thông tin quan trọng từ API
                    int maTK = tk.getMaTK();
                    String role = tk.getVaiTro();
                    int maPhong = tk.getMaPhong();

                    if (maTK == 0) {
                        Toast.makeText(LoginActivity.this, "Lỗi: API Đăng nhập trả về maTK = 0! Kiểm tra lại Model TaiKhoan.", Toast.LENGTH_LONG).show();
                        Log.e("LOGIN_ERROR", "maTK bằng 0. Kiểm tra file TaiKhoan.java xem tên biến có khớp JSON Server không.");
                        return;
                    }

                    // Lưu thông tin vào SharedPreferences để dùng cho các màn hình sau
                    SharedPreferences.Editor editor = getSharedPreferences("USER_DATA", MODE_PRIVATE).edit();

                    // ĐÃ SỬA: "maTK" thành "MaTK" (Chữ M viết hoa)
                    editor.putInt("MaTK", maTK);

                    editor.putString("hoTen", tk.getHoTen());
                    editor.putString("vaiTro", role);
                    editor.putInt("maPhong", maPhong);
                    editor.apply();

                    Log.d("LOGIN_DEBUG", "Đã lưu thành công MaTK: " + maTK + " - maPhong: " + maPhong);

                    dieuHuongTheoQuyen(role, maPhong);
                } else {
                    Log.e("LOI_API", "Mã lỗi: " + response.code());
                    Toast.makeText(LoginActivity.this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TaiKhoan> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void dieuHuongTheoQuyen(String role, int maPhong) {
        Intent intent;

        // Dùng equalsIgnoreCase để tránh lỗi nếu chữ ADMIN bị viết thường
        if ("ADMIN".equalsIgnoreCase(role)) {
            intent = new Intent(this, AdminActivity.class);
            startActivity(intent);
            finish();
        } else {
            // --- ĐÂY LÀ CHỖ RÀO LỖI: NGĂN CHẶN USER CHƯA CÓ PHÒNG ---
            if (maPhong == 0) {
                Toast.makeText(this, "Tài khoản của bạn chưa được gán phòng! Vui lòng liên hệ chủ trọ.", Toast.LENGTH_LONG).show();

                // Xóa sạch SharedPreferences để tránh bị kẹt Auto-login lần sau mở app
                getSharedPreferences("USER_DATA", MODE_PRIVATE).edit().clear().apply();
                return; // Kết thúc hàm tại đây, không cho qua màn hình UserActivity
            }

            intent = new Intent(this, UserActivity.class);
            intent.putExtra("MAPHONG_KEY", maPhong);
            startActivity(intent);
            finish();
        }
    }
}