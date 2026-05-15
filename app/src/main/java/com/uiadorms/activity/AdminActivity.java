package com.uiadorms.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.ThongKeResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private TextView tvAdminName, tvSuCoCho;
    private MaterialCardView btnKhachThue, btnQuanLyPhong, btnThuTien, btnHopDong,
            btnTinNhan, btnThongKe, btnSettings, btnSuCo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // 1. ÁNH XẠ VIEW
        initViews();

        // 2. HIỂN THỊ TÊN ADMIN
        loadAdminName();

        // 3. LOAD DỮ LIỆU DASHBOARD TỪ API
        fetchDashboardData();

        // 4. GẮN SỰ KIỆN CLICK
        setClickListeners();
    }

    private void initViews() {
        tvAdminName = findViewById(R.id.tv_admin_name);
        tvSuCoCho = findViewById(R.id.tv_su_co_cho);

        btnSuCo = findViewById(R.id.btn_su_co);
        btnKhachThue = findViewById(R.id.btn_khach_thue);
        btnQuanLyPhong = findViewById(R.id.btn_quan_ly_phong);
        btnThuTien = findViewById(R.id.btn_thu_tien);
        btnHopDong = findViewById(R.id.btn_hop_dong);
        btnTinNhan = findViewById(R.id.btn_tin_nhan);
        btnThongKe = findViewById(R.id.btn_thong_ke);
        btnSettings = findViewById(R.id.btn_settings);
    }

    private void loadAdminName() {
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
        String hoTen = pref.getString("hoTen", "Boss");

        if (tvAdminName != null) {
            tvAdminName.setText("Chào " + hoTen + "! 👑");
        }
    }

    private void setClickListeners() {
        // --- CHUYỂN SANG MÀN HÌNH DANH SÁCH SỰ CỐ ---
        if (btnSuCo != null) {
            btnSuCo.setOnClickListener(v ->
                    startActivity(new Intent(AdminActivity.this, DanhSachSuCoActivity.class)));
        }

        // --- CÁC TÍNH NĂNG CHÍNH ---
        if (btnKhachThue != null) {
            btnKhachThue.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(AdminActivity.this, KhachThueActivity.class));
                } catch (Exception e) {
                    Toast.makeText(this, "Chưa khai báo KhachThueActivity!", Toast.LENGTH_SHORT).show();
                    Log.e("AdminActivity", "Lỗi mở KhachThue: " + e.getMessage());
                }
            });
        }

        if (btnQuanLyPhong != null) {
            btnQuanLyPhong.setOnClickListener(v ->
                    startActivity(new Intent(AdminActivity.this, QuanLyPhongActivity.class)));
        }

        if (btnThuTien != null) {
            btnThuTien.setOnClickListener(v ->
                    startActivity(new Intent(AdminActivity.this, DuyetHoaDonActivity.class)));
        }

        if (btnHopDong != null) {
            btnHopDong.setOnClickListener(v ->
                    startActivity(new Intent(AdminActivity.this, QuanLyHopDongActivity.class)));
        }

        if (btnTinNhan != null) {
            btnTinNhan.setOnClickListener(v ->
                    startActivity(new Intent(AdminActivity.this, AdminInboxActivity.class)));
        }

        if (btnThongKe != null) {
            btnThongKe.setOnClickListener(v ->
                    startActivity(new Intent(AdminActivity.this, ThongKeActivity.class)));
        }

        // Đã update: Nối thẳng vào màn hình Cài Đặt vừa làm!
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v ->
                    startActivity(new Intent(AdminActivity.this, CaiDatActivity.class)));
        }

        // --- ĐĂNG XUẤT ---
        Button btnLogout = findViewById(R.id.btn_logout_admin);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutDialog());
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(AdminActivity.this)
                .setTitle("Đăng xuất")
                .setMessage("Boss muốn thoát tài khoản thật à?")
                .setPositiveButton("Thoát", (dialog, which) -> {
                    SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
                    pref.edit().clear().apply();

                    Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void fetchDashboardData() {
        // Gọi API lấy thống kê thật từ Server
        ApiService apiService = RetrofitClient.getApiService();
        apiService.getThongKeAdmin().enqueue(new Callback<ThongKeResponse>() {
            @Override
            public void onResponse(Call<ThongKeResponse> call, Response<ThongKeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int soSuCo = response.body().getSuCo();

                    if (tvSuCoCho != null) {
                        // Thêm số 0 đằng trước cho đẹp (01, 02, 09)
                        if (soSuCo > 0 && soSuCo < 10) {
                            tvSuCoCho.setText("0" + soSuCo);
                        } else {
                            tvSuCoCho.setText(String.valueOf(soSuCo));
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<ThongKeResponse> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi lấy thống kê dashboard: " + t.getMessage());
                if (tvSuCoCho != null) {
                    tvSuCoCho.setText("0"); // Lỗi thì cho về 0
                }
            }
        });
    }

    // Load lại dữ liệu mỗi khi quay lại màn hình này (ví dụ: vừa xử lý xong sự cố, quay ra số phải giảm)
    @Override
    protected void onResume() {
        super.onResume();
        fetchDashboardData();
    }
}