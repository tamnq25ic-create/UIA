package com.uiadorms.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.KhachThue;
import com.uiadorms.model.Invoice;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserActivity extends AppCompatActivity {

    private TextView tvTotalMain, tvGreeting, tvDate;
    private ImageButton btnNotifications, btnHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        // 1. LẤY MÃ TÀI KHOẢN TỪ SHARED PREFERENCES (ĐÃ SỬA CHỮ "MaTK" IN HOA)
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
        int maTK = pref.getInt("MaTK", 0); // <--- LỖI NẰM Ở ĐÂY NÈ SẾP, GIỜ FIX RỒI ĐÓ!
        int maPhongBanDau = pref.getInt("maPhong", 0);

        Log.d("DEBUG_DATA", "MaTK: " + maTK + ", maPhong ban đầu: " + maPhongBanDau);

        // 2. ÁNH XẠ GIAO DIỆN
        MaterialCardView btnBaoSuCo = findViewById(R.id.btn_sc);
        MaterialCardView btnHopDong = findViewById(R.id.btn_hd);
        MaterialCardView btnDienNuoc = findViewById(R.id.btn_dn);
        MaterialCardView btnChat = findViewById(R.id.btn_chat);
        MaterialCardView btnCaiDat = findViewById(R.id.btn_cn);
        Button btnThanhToanNgay = findViewById(R.id.btn_pay_main);

        btnNotifications = findViewById(R.id.btn_notifications);
        btnHistory = findViewById(R.id.btn_history);

        tvTotalMain = findViewById(R.id.tv_total_main);
        tvGreeting = findViewById(R.id.tv_greeting);
        tvDate = findViewById(R.id.tv_date);

        // 3. LOAD DATA TỪ API
        loadUserInfo(maTK);

        SimpleDateFormat sdf = new SimpleDateFormat("'Tháng' MM, yyyy", new Locale("vi", "VN"));
        tvDate.setText(sdf.format(new Date()));

        // 4. BẮT SỰ KIỆN CLICK
        btnHopDong.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, HopDongActivity.class);
            startActivity(intent);
        });

        btnThanhToanNgay.setOnClickListener(v -> {
            int currentRoom = getSharedPreferences("USER_DATA", MODE_PRIVATE).getInt("maPhong", 0);
            Intent intent = new Intent(UserActivity.this, HoaDonActivity.class);
            intent.putExtra("MAPHONG_KEY", currentRoom);
            startActivity(intent);
        });

        btnHistory.setOnClickListener(v -> {
            int currentRoom = getSharedPreferences("USER_DATA", MODE_PRIVATE).getInt("maPhong", 0);
            Intent intent = new Intent(UserActivity.this, HoaDonActivity.class);
            intent.putExtra("MAPHONG_KEY", currentRoom);
            startActivity(intent);
        });

        btnBaoSuCo.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, BaoSuCoActivity.class);
            startActivity(intent);
        });

        btnDienNuoc.setOnClickListener(v -> {
            int currentRoom = getSharedPreferences("USER_DATA", MODE_PRIVATE).getInt("maPhong", 0);
            Intent intent = new Intent(UserActivity.this, DienNuocActivity.class);
            intent.putExtra("MAPHONG_KEY", currentRoom);
            startActivity(intent);
        });

        btnChat.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, ChatActivity.class);
            startActivity(intent);
        });

        btnCaiDat.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        btnNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, ThongBaoActivity.class);
            startActivity(intent);
        });
    }

    // --- HÀM GỌI API LẤY THÔNG TIN USER ---
    private void loadUserInfo(int maTK) {
        if (maTK == 0) {
            Log.e("USER_ERROR", "Mã TK bằng 0, không thể tải Profile!");
            return;
        }

        ApiService apiService = RetrofitClient.getApiService();
        apiService.getProfile(maTK).enqueue(new Callback<KhachThue>() {
            @Override
            public void onResponse(Call<KhachThue> call, Response<KhachThue> response) {
                if (response.isSuccessful() && response.body() != null) {
                    KhachThue khachThue = response.body();
                    String hoTen = khachThue.getTenKhach() != null ? khachThue.getTenKhach() : "Khách";
                    int maPhongActual = khachThue.getMaPhong();

                    // Cập nhật SharedPreferences
                    SharedPreferences.Editor editor = getSharedPreferences("USER_DATA", MODE_PRIVATE).edit();
                    editor.putInt("maPhong", maPhongActual);
                    editor.apply();

                    if (tvGreeting != null) {
                        tvGreeting.setText("Hi, " + hoTen);
                    }

                    // Load tổng tiền sau khi có mã phòng chuẩn từ Profile
                    loadTongTien(maPhongActual);
                } else {
                    Log.e("API_ERROR", "Không tìm thấy user, code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<KhachThue> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi tải Profile: " + t.getMessage());
            }
        });
    }

    // --- HÀM GỌI API LẤY TỔNG TIỀN CHƯA ĐÓNG ---
    private void loadTongTien(int maPhong) {
        if (maPhong == 0) return;

        ApiService apiService = RetrofitClient.getApiService();
        apiService.getDienNuocByMaPhong(maPhong).enqueue(new Callback<List<Invoice>>() {
            @Override
            public void onResponse(Call<List<Invoice>> call, Response<List<Invoice>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Invoice> invoiceList = response.body();
                    double tongTien = 0;

                    for (Invoice inv : invoiceList) {
                        if (!inv.isPaid()) {
                            tongTien += inv.getTongTien();
                        }
                    }

                    if (tvTotalMain != null) {
                        tvTotalMain.setText(String.format(Locale.US, "%,.0fđ", tongTien));
                    }
                } else {
                    if (tvTotalMain != null) {
                        tvTotalMain.setText("0đ");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Invoice>> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi load tổng tiền: " + t.getMessage());
                if (tvTotalMain != null) {
                    tvTotalMain.setText("0đ");
                }
            }
        });
    }
}