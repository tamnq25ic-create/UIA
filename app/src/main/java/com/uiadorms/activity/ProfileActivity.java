package com.uiadorms.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.KhachThue;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvRole, tvId, tvRoom;
    private MaterialCardView btnChangePass;
    private FloatingActionButton btnEditAvatar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 1. Toolbar & Navigation
        Toolbar toolbar = findViewById(R.id.toolbar_profile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // 2. Ánh xạ View
        tvName = findViewById(R.id.tv_profile_name);
        tvRole = findViewById(R.id.tv_profile_role); // Đây là chỗ hiển thị SĐT
        tvId = findViewById(R.id.tv_profile_id);     // Đây là chỗ hiển thị CCCD
        tvRoom = findViewById(R.id.tv_profile_room);

        // --- THÊM: Ánh xạ nút Đổi mật khẩu và Sửa ảnh ---
        btnChangePass = findViewById(R.id.btn_change_password);
        btnEditAvatar = findViewById(R.id.btn_edit_avatar);
        Button btnLogout = findViewById(R.id.btn_logout);

        // 3. Lấy dữ liệu SharedPreferences
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
        int maTK = pref.getInt("MaTK", 0);

        // 4. Load Profile từ API
        if (maTK != 0) {
            loadProfileFromAPI(maTK);
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy mã tài khoản!", Toast.LENGTH_LONG).show();
        }

        // 5. SỰ KIỆN CLICK: NHẢY SANG TRANG ĐỔI MẬT KHẨU
        if (btnChangePass != null) {
            btnChangePass.setOnClickListener(v -> {
                Log.d("DEBUG_PROFILE", "Đang nhảy sang trang Đổi mật khẩu");
                Intent intent = new Intent(ProfileActivity.this, DoiMatKhauActivity.class);
                startActivity(intent);
            });
        }

        // 6. SỰ KIỆN CLICK: SỬA ẢNH (Tạm thời thông báo)
        if (btnEditAvatar != null) {
            btnEditAvatar.setOnClickListener(v -> {
                Toast.makeText(this, "Tính năng đổi ảnh đang phát triển!", Toast.LENGTH_SHORT).show();
            });
        }

        // 7. ĐĂNG XUẤT
        btnLogout.setOnClickListener(v -> {
            pref.edit().clear().apply();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadProfileFromAPI(int maTK) {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.getProfile(maTK).enqueue(new Callback<KhachThue>() {
            @Override
            public void onResponse(Call<KhachThue> call, Response<KhachThue> response) {
                if (response.isSuccessful() && response.body() != null) {
                    KhachThue khachThue = response.body();

                    // Đổ dữ liệu vào giao diện
                    tvName.setText(khachThue.getTenKhach() != null ? khachThue.getTenKhach() : "Chưa có tên");
                    tvRole.setText(khachThue.getSoDienThoai() != null ? khachThue.getSoDienThoai() : "Chưa cập nhật");
                    tvId.setText(khachThue.getCccd() != null ? khachThue.getCccd() : "Chưa cập nhật");

                    int room = khachThue.getMaPhong();
                    tvRoom.setText(room == 0 ? "Chưa xếp phòng" : "Phòng số " + room);

                } else {
                    Log.e("DEBUG_PROFILE", "Lỗi Server: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<KhachThue> call, Throwable t) {
                Log.e("DEBUG_PROFILE", "Lỗi kết nối: " + t.getMessage());
                Toast.makeText(ProfileActivity.this, "Không thể tải hồ sơ!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}