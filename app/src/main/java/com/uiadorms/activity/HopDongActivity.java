package com.uiadorms.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.HopDong;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HopDongActivity extends AppCompatActivity {

    private TextView tvNgayKy, tvNgayHetHan, tvTienCoc, tvTienPhong, tvMaHopDong, tvStatus;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hop_dong);

        // Cài đặt Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar_hopdong);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Ánh xạ View
        tvNgayKy = findViewById(R.id.tv_ngay_ky);
        tvNgayHetHan = findViewById(R.id.tv_ngay_het_han);
        tvTienCoc = findViewById(R.id.tv_tien_coc);
        tvTienPhong = findViewById(R.id.tv_tien_phong);
        tvMaHopDong = findViewById(R.id.tv_ma_hop_dong);
        tvStatus = findViewById(R.id.tv_contract_status);
        progressBar = findViewById(R.id.pb_hopdong);

        // --- LỖI Ở ĐÂY ĐÃ ĐƯỢC FIX: CHỮ "MaTK" IN HOA ---
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
        int maTK = pref.getInt("MaTK", 0);

        // Tạm thời comment cái Toast này lại cho app nó chuyên nghiệp, kkk
        // Toast.makeText(this, "Mã TK đang truyền lên là: " + maTK, Toast.LENGTH_LONG).show();

        if (maTK != 0) {
            loadHopDong(maTK); // Gọi hàm tải dữ liệu qua API
        } else {
            Toast.makeText(this, "Không tìm thấy mã tài khoản!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadHopDong(int maTK) {
        progressBar.setVisibility(View.VISIBLE);

        // Khởi tạo Retrofit
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<HopDong>> call = apiService.getHopDongByMaKhach(maTK);

        call.enqueue(new Callback<List<HopDong>>() {
            @Override
            public void onResponse(Call<List<HopDong>> call, Response<List<HopDong>> response) {
                progressBar.setVisibility(View.GONE);

                // Kiểm tra API trả về thành công và có dữ liệu
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {

                    // Lấy hợp đồng đầu tiên trong danh sách trả về
                    HopDong hd = response.body().get(0);

                    // Gắn dữ liệu lên Giao diện
                    tvNgayKy.setText(hd.getNgayKy() != null ? hd.getNgayKy() : "--");
                    tvNgayHetHan.setText(hd.getNgayHetHan() != null ? hd.getNgayHetHan() : "--");
                    tvTienCoc.setText(String.format(java.util.Locale.US, "%,.0fđ", hd.getTienCoc()));

                    // Kiểm tra và lấy giá thuê từ Object Phong đi kèm
                    if (hd.getPhong() != null) {
                        tvTienPhong.setText(String.format(java.util.Locale.US, "%,.0fđ", hd.getPhong().getGiaThue()));

                        // --- BẮT ĐẦU LƯU MAPHONG CHO MÀN HÌNH ĐIỆN NƯỚC XÀI ---
                        int maPhongThucTe = hd.getPhong().getMaPhong();
                        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
                        SharedPreferences.Editor editor = pref.edit();
                        editor.putInt("maPhong", maPhongThucTe);
                        editor.apply();
                        Log.d("HOPDONG_DEBUG", "Đã lưu lén maPhong = " + maPhongThucTe + " để lát Điện Nước xài!");
                        // --- KẾT THÚC LƯU MAPHONG ---

                    } else {
                        tvTienPhong.setText("Chưa có phòng");
                    }

                    tvMaHopDong.setText("HD" + hd.getMaHopDong());

                    // Cập nhật trạng thái và đổi màu chữ
                    String status = hd.getTrangThai();
                    if (status != null) {
                        tvStatus.setText(status);
                        if (status.equalsIgnoreCase("Đã ký") || status.contains("hiệu lực") || status.equalsIgnoreCase("Còn hiệu lực")) {
                            tvStatus.setTextColor(android.graphics.Color.parseColor("#32D74B"));
                        }
                    }
                } else {
                    Toast.makeText(HopDongActivity.this, "Chưa có hợp đồng nào!", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<HopDong>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(HopDongActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("API_ERROR", "Lỗi khi lấy Hợp Đồng: ", t);
            }
        });
    }
}