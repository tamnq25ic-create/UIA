package com.uiadorms.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.model.Phong;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ThemPhongActivity extends AppCompatActivity {

    private EditText edtTen, edtGia, edtLoai;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_phong);

        // 1. Ánh xạ
        edtTen = findViewById(R.id.edt_ten_phong);
        edtGia = findViewById(R.id.edt_gia_phong);
        edtLoai = findViewById(R.id.edt_loai_phong);
        ImageView btnBack = findViewById(R.id.btn_back_phong);
        MaterialButton btnSave = findViewById(R.id.btn_save_phong);

        // 2. Quay lại
        btnBack.setOnClickListener(v -> finish());

        // 3. Xử lý lưu
        btnSave.setOnClickListener(v -> {
            String ten = edtTen.getText().toString().trim();
            String giaStr = edtGia.getText().toString().trim();
            String loai = edtLoai.getText().toString().trim();

            if (ten.isEmpty() || giaStr.isEmpty()) {
                Toast.makeText(this, "Tên phòng và Giá không được để trống!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tạo đối tượng Phòng mới
            Phong phongMoi = new Phong();
            phongMoi.setTenPhong(ten);
            phongMoi.setGiaThue(Double.parseDouble(giaStr));
            phongMoi.setLoaiPhong(loai.isEmpty() ? "Thường" : loai);
            phongMoi.setTrangThai("Trống"); // Tự gán trạng thái vipro luôn

            // Gọi API
            savePhongToServer(phongMoi);
        });
    }

    private void savePhongToServer(Phong phong) {
        // Link API (Nhớ check IP sếp nha)
        String baseUrl = "http://192.168.137.1:8888/TroUIA/";

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);

        apiService.addPhong(phong).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ThemPhongActivity.this, "Vipro! Thêm phòng thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ThemPhongActivity.this, "Lỗi Server: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ThemPhongActivity.this, "Mất kết nối!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}