package com.uiadorms.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.uiadorms.R;
import com.uiadorms.model.KhachThue;
import com.uiadorms.api.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ThemKhachThueActivity extends AppCompatActivity {

    private EditText edtTen, edtSdt, edtCccd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_khach_thue);

        // 1. Ánh xạ (Chỉ giữ lại Tên, SĐT, CCCD vì mình chưa xếp phòng)
        edtTen = findViewById(R.id.edt_ten_khach);
        edtSdt = findViewById(R.id.edt_sdt_khach);
        edtCccd = findViewById(R.id.edt_cccd_khach);
        ImageView btnBack = findViewById(R.id.btn_back_add);
        MaterialButton btnSave = findViewById(R.id.btn_save_tenant);

        // 2. Nút Quay lại
        btnBack.setOnClickListener(v -> finish());

        // 3. Nút Lưu
        btnSave.setOnClickListener(v -> {
            String ten = edtTen.getText().toString().trim();
            String sdt = edtSdt.getText().toString().trim();
            String cccd = edtCccd.getText().toString().trim();

            if (ten.isEmpty() || sdt.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ Tên và SĐT!", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Đang gửi dữ liệu lên Server...", Toast.LENGTH_SHORT).show();

            // Tạo Object KhachThue mới
            KhachThue khachMoi = new KhachThue();
            khachMoi.setTenKhach(ten);
            khachMoi.setSoDienThoai(sdt);
            khachMoi.setCccd(cccd);

            // 🚨 SỬA Ở ĐÂY: Xóa bỏ vụ PhongObj phức tạp đi!
            // Khách mới thêm chưa có phòng, sếp gán thẳng bằng null cho gọn.
            khachMoi.setPhong(null);

            // Gọi API lưu lên Server
            saveToServer(khachMoi);
        });
    }

    private void saveToServer(KhachThue khachMoi) {
        String baseUrl = "http://192.168.137.1:8888/TroUIA/";

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);

        apiService.addKhachThue(khachMoi).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ThemKhachThueActivity.this, "🎉 Thêm thành công!", Toast.LENGTH_SHORT).show();
                    finish(); // Thêm xong tự động đóng trang này
                } else {
                    Toast.makeText(ThemKhachThueActivity.this, "❌ Lỗi Server: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ThemKhachThueActivity.this, "⚠️ Mất kết nối! Kiểm tra lại IP hoặc WiFi", Toast.LENGTH_LONG).show();
            }
        });
    }
}