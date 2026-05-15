package com.uiadorms.activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.ThongKeResponse;

import java.text.DecimalFormat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ThongKeActivity extends AppCompatActivity {

    private TextView tvDoanhThu, tvPhongTrong, tvKhachThue, tvHoaDonNo, tvSuCo;
    private ImageView btnBack;
    private ApiService apiService; // Khai báo ApiService

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thong_ke);

        // 1. Ánh xạ
        tvDoanhThu = findViewById(R.id.tv_doanh_thu);
        tvPhongTrong = findViewById(R.id.tv_phong_trong);
        tvKhachThue = findViewById(R.id.tv_khach_thue);
        tvHoaDonNo = findViewById(R.id.tv_hoa_don_no);
        tvSuCo = findViewById(R.id.tv_su_co_thong_ke);
        btnBack = findViewById(R.id.btn_back_thong_ke);

        // 2. Khởi tạo Retrofit
        apiService = RetrofitClient.getApiService();

        // 3. Sự kiện Back
        btnBack.setOnClickListener(v -> finish());

        // 4. Load Dữ Liệu TỪ DATABASE
        loadThongKeTuServer();
    }

    private void loadThongKeTuServer() {
        Toast.makeText(this, "Đang lấy dữ liệu...", Toast.LENGTH_SHORT).show();

        // Gắn trạng thái chờ lên giao diện trước khi gọi mạng
        tvDoanhThu.setText("Đang tải...");
        tvPhongTrong.setText("...");
        tvKhachThue.setText("...");
        tvHoaDonNo.setText("...");
        tvSuCo.setText("...");

        // Gọi API lấy dữ liệu thống kê
        apiService.getThongKeAdmin().enqueue(new Callback<ThongKeResponse>() {
            @Override
            public void onResponse(Call<ThongKeResponse> call, Response<ThongKeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Thành công: Đắp số liệu thật lên UI
                    ThongKeResponse data = response.body();
                    updateUI(data);
                } else {
                    // Lỗi từ server (404, 500,...)
                    int statusCode = response.code();
                    Toast.makeText(ThongKeActivity.this, "Lỗi server mã: " + statusCode, Toast.LENGTH_LONG).show();
                    Log.e("API_ERROR", "Lỗi mã: " + statusCode + " - Message: " + response.message());

                    // Cập nhật UI để sếp biết nó bị lỗi API
                    tvDoanhThu.setText("Lỗi Server");
                    tvPhongTrong.setText("-");
                    tvKhachThue.setText("-");
                    tvHoaDonNo.setText("-");
                    tvSuCo.setText("-");
                }
            }

            @Override
            public void onFailure(Call<ThongKeResponse> call, Throwable t) {
                // Rớt mạng, sai IP, hoặc sai port (Lỗi hay gặp nhất)
                Toast.makeText(ThongKeActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("API_FAILURE", "Lỗi: " + t.getMessage());

                // Cập nhật UI để sếp biết nó không gọi được tới server
                tvDoanhThu.setText("Mất kết nối");
                tvPhongTrong.setText("!");
                tvKhachThue.setText("!");
                tvHoaDonNo.setText("!");
                tvSuCo.setText("!");
            }
        });
    }

    private void updateUI(ThongKeResponse data) {
        // Format tiền cho đẹp
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvDoanhThu.setText(formatter.format(data.getTongDoanhThu()) + " VNĐ");

        // Set các thông số khác
        tvPhongTrong.setText(String.valueOf(data.getPhongTrong()));
        tvKhachThue.setText(String.valueOf(data.getKhachThue()));
        tvHoaDonNo.setText(String.valueOf(data.getHoaDonNo()));
        tvSuCo.setText(String.valueOf(data.getSuCo()));
    }
}