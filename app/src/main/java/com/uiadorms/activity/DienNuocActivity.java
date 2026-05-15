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
import com.uiadorms.model.ChiTietHoaDon;
import com.uiadorms.model.Invoice;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DienNuocActivity extends AppCompatActivity {

    private TextView tvDienCu, tvDienMoi, tvDienTotal, tvNuocCu, tvNuocMoi, tvNuocTotal;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dien_nuoc);

        // Khởi tạo giao diện
        Toolbar toolbar = findViewById(R.id.toolbar_diennuoc);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvDienCu = findViewById(R.id.tv_dien_cu);
        tvDienMoi = findViewById(R.id.tv_dien_moi);
        tvDienTotal = findViewById(R.id.tv_dien_total);
        tvNuocCu = findViewById(R.id.tv_nuoc_cu);
        tvNuocMoi = findViewById(R.id.tv_nuoc_moi);
        tvNuocTotal = findViewById(R.id.tv_nuoc_total);
        progressBar = findViewById(R.id.pb_diennuoc);

        // Lấy mã phòng
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
        int maPhong = pref.getInt("maPhong", 0);

        if (maPhong == 0 && getIntent().hasExtra("MAPHONG_KEY")) {
            maPhong = getIntent().getIntExtra("MAPHONG_KEY", 0);
        }

        if (maPhong != 0) {
            loadHoaDonMoiNhat(maPhong);
        } else {
            Toast.makeText(this, "Không tìm thấy mã phòng!", Toast.LENGTH_SHORT).show();
        }
    }

    // BƯỚC 1: LẤY HÓA ĐƠN MỚI NHẤT
    private void loadHoaDonMoiNhat(int maPhong) {
        progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = RetrofitClient.getApiService();
        Call<List<Invoice>> call = apiService.getDienNuocByMaPhong(maPhong);

        call.enqueue(new Callback<List<Invoice>>() {
            @Override
            public void onResponse(Call<List<Invoice>> call, Response<List<Invoice>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Invoice> listHoaDon = response.body();

                    if (listHoaDon.isEmpty()) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(DienNuocActivity.this, "Phòng này chưa có hóa đơn nào!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Tùy theo API trả về. Thường ORDER BY DESC thì cái đầu tiên là mới nhất
                    Invoice hoaDonMoiNhat = listHoaDon.get(0);

                    // Chuyển sang Bước 2: Load chi tiết của hóa đơn này
                    loadChiSoDienNuoc(hoaDonMoiNhat.getMaHD());

                } else {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(DienNuocActivity.this, "Lỗi Server: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Invoice>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(DienNuocActivity.this, "Không kết nối được server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // BƯỚC 2: TẢI CHI TIẾT VÀ BÓC TÁCH CHỈ SỐ
    private void loadChiSoDienNuoc(int maHD) {
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<ChiTietHoaDon>> call = apiService.getChiTietHoaDon(maHD);

        call.enqueue(new Callback<List<ChiTietHoaDon>>() {
            @Override
            public void onResponse(Call<List<ChiTietHoaDon>> call, Response<List<ChiTietHoaDon>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<ChiTietHoaDon> details = response.body();

                    int dCu = 0, dMoi = 0, nCu = 0, nMoi = 0;

                    // Dùng vòng lặp tìm đúng Tiền Điện và Tiền Nước
                    for (ChiTietHoaDon ct : details) {
                        if (ct.getLoaiKhoanThu() != null) {
                            if (ct.getLoaiKhoanThu().equalsIgnoreCase("Tiền Điện") || ct.getLoaiKhoanThu().equalsIgnoreCase("Tien Dien")) {
                                dCu = (ct.getChiSoCu() != null) ? ct.getChiSoCu() : 0;
                                dMoi = (ct.getChiSoMoi() != null) ? ct.getChiSoMoi() : 0;
                            }
                            else if (ct.getLoaiKhoanThu().equalsIgnoreCase("Tiền Nước") || ct.getLoaiKhoanThu().equalsIgnoreCase("Tien Nuoc")) {
                                nCu = (ct.getChiSoCu() != null) ? ct.getChiSoCu() : 0;
                                nMoi = (ct.getChiSoMoi() != null) ? ct.getChiSoMoi() : 0;
                            }
                        }
                    }

                    // Set lên UI
                    tvDienCu.setText(String.valueOf(dCu));
                    tvDienMoi.setText(String.valueOf(dMoi));
                    tvDienTotal.setText("Tiêu thụ: " + (dMoi - dCu) + " kWh");

                    tvNuocCu.setText(String.valueOf(nCu));
                    tvNuocMoi.setText(String.valueOf(nMoi));
                    tvNuocTotal.setText("Tiêu thụ: " + (nMoi - nCu) + " m³");

                } else {
                    Toast.makeText(DienNuocActivity.this, "Không tải được chi tiết hóa đơn!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ChiTietHoaDon>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(DienNuocActivity.this, "Mất kết nối mạng khi tải chi tiết!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}