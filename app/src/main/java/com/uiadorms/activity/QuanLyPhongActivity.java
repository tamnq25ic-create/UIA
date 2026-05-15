package com.uiadorms.activity;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.uiadorms.R;
import com.uiadorms.adapter.PhongAdapter;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.ChiTietHoaDon;
import com.uiadorms.model.DienNuocRequest;
import com.uiadorms.model.Invoice;
import com.uiadorms.model.Phong;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuanLyPhongActivity extends AppCompatActivity {

    private RecyclerView rvPhong;
    private ExtendedFloatingActionButton fabThemPhong;
    private SwipeRefreshLayout swipeRefresh;
    private PhongAdapter adapter;
    private List<Phong> listPhong = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_phong);

        // 1. Ánh xạ
        rvPhong = findViewById(R.id.rv_danh_sach_phong);
        fabThemPhong = findViewById(R.id.fab_them_phong);
        swipeRefresh = findViewById(R.id.swipe_refresh_phong);
        ImageView btnBack = findViewById(R.id.btn_back_ds_phong);

        // 2. Setup RecyclerView
        adapter = new PhongAdapter(listPhong);
        rvPhong.setLayoutManager(new LinearLayoutManager(this));
        rvPhong.setAdapter(adapter);

        // ==========================================
        // 🚨 ĐÃ MỞ KHÓA BẮT SỰ KIỆN CLICK Ở ĐÂY NÈ SẾP
        // ==========================================
        adapter.setOnItemClickListener(phong -> {
            // Check nếu phòng trống thì khỏi chốt số mất công
            if (phong.getTrangThai() != null && (phong.getTrangThai().toLowerCase().contains("tr") || phong.getTrangThai().toLowerCase().contains("trong"))) {
                Toast.makeText(this, "Phòng này đang trống, chưa có ai thuê sếp ơi!", Toast.LENGTH_SHORT).show();
            } else {
                // Phòng đã thuê -> Bắt đầu lấy số cũ và bung Dialog
                laySoCuVaBungDialog(phong);
            }
        });

        // 3. Sự kiện bấm nút Back
        btnBack.setOnClickListener(v -> finish());

        // 4. Bấm dấu + để đi Thêm Phòng
        fabThemPhong.setOnClickListener(v -> {
            Intent intent = new Intent(this, ThemPhongActivity.class);
            startActivity(intent);
        });

        // 5. Vuốt để làm mới
        swipeRefresh.setOnRefreshListener(this::loadData);

        // Load data lần đầu
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        swipeRefresh.setRefreshing(true);

        ApiService apiService = RetrofitClient.getApiService();
        apiService.getAllPhong().enqueue(new Callback<List<Phong>>() {
            @Override
            public void onResponse(Call<List<Phong>> call, Response<List<Phong>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    listPhong.clear();
                    listPhong.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(QuanLyPhongActivity.this, "Không có dữ liệu!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Phong>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(QuanLyPhongActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // =========================================================================
    // HÀM 1: LẤY SỐ CŨ CỦA PHÒNG RỒI MỚI BUNG DIALOG
    // =========================================================================
    public void laySoCuVaBungDialog(Phong phong) {
        swipeRefresh.setRefreshing(true); // Quay quay tí cho user biết đang load
        ApiService apiService = RetrofitClient.getApiService();

        apiService.getDienNuocByMaPhong(phong.getMaPhong()).enqueue(new Callback<List<Invoice>>() {
            @Override
            public void onResponse(Call<List<Invoice>> call, Response<List<Invoice>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Invoice hoaDonMoiNhat = response.body().get(0);
                    layChiTietVaBungDialog(phong, hoaDonMoiNhat.getMaHD());
                } else {
                    swipeRefresh.setRefreshing(false);
                    Calendar cal = Calendar.getInstance();
                    showDialogNhapDienNuoc(phong.getMaPhong(), phong.getTenPhong(), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR), 0, 0);
                }
            }

            @Override
            public void onFailure(Call<List<Invoice>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(QuanLyPhongActivity.this, "Lỗi mạng!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void layChiTietVaBungDialog(Phong phong, int maHD) {
        RetrofitClient.getApiService().getChiTietHoaDon(maHD).enqueue(new Callback<List<ChiTietHoaDon>>() {
            @Override
            public void onResponse(Call<List<ChiTietHoaDon>> call, Response<List<ChiTietHoaDon>> response) {
                swipeRefresh.setRefreshing(false);
                int dCu = 0, nCu = 0;
                if (response.isSuccessful() && response.body() != null) {
                    for (ChiTietHoaDon ct : response.body()) {
                        if (ct.getLoaiKhoanThu() != null) {
                            if (ct.getLoaiKhoanThu().contains("Điện") || ct.getLoaiKhoanThu().contains("Dien")) {
                                dCu = (ct.getChiSoMoi() != null) ? ct.getChiSoMoi() : 0;
                            } else if (ct.getLoaiKhoanThu().contains("Nước") || ct.getLoaiKhoanThu().contains("Nuoc")) {
                                nCu = (ct.getChiSoMoi() != null) ? ct.getChiSoMoi() : 0;
                            }
                        }
                    }
                }

                Calendar cal = Calendar.getInstance();
                showDialogNhapDienNuoc(phong.getMaPhong(), phong.getTenPhong(), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR), dCu, nCu);
            }

            @Override
            public void onFailure(Call<List<ChiTietHoaDon>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(QuanLyPhongActivity.this, "Lỗi lấy chi tiết!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // =========================================================================
    // HÀM 2: BUNG DIALOG CHỐT SỐ
    // =========================================================================
    private void showDialogNhapDienNuoc(int maPhong, String tenPhong, int thang, int nam, int soDienCu, int soNuocCu) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_nhap_dien_nuoc);

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);

        TextView tvTenPhong = dialog.findViewById(R.id.tv_ten_phong_dialog);
        TextInputEditText edtSdtCu = dialog.findViewById(R.id.edt_so_dien_cu);
        TextInputEditText edtSdtMoi = dialog.findViewById(R.id.edt_so_dien_moi);
        TextInputEditText edtNuocCu = dialog.findViewById(R.id.edt_so_nuoc_cu);
        TextInputEditText edtNuocMoi = dialog.findViewById(R.id.edt_so_nuoc_moi);
        Button btnLuu = dialog.findViewById(R.id.btn_luu_dialog);
        Button btnHuy = dialog.findViewById(R.id.btn_huy_dialog);

        tvTenPhong.setText("Chốt Điện Nước - " + tenPhong);
        edtSdtCu.setText(String.valueOf(soDienCu));
        edtNuocCu.setText(String.valueOf(soNuocCu));

        btnHuy.setOnClickListener(v -> dialog.dismiss());

        btnLuu.setOnClickListener(v -> {
            String strDienMoi = edtSdtMoi.getText().toString().trim();
            String strNuocMoi = edtNuocMoi.getText().toString().trim();

            if (TextUtils.isEmpty(strDienMoi) || TextUtils.isEmpty(strNuocMoi)) {
                Toast.makeText(this, "Sếp ơi, nhập đủ số mới nhé!", Toast.LENGTH_SHORT).show();
                return;
            }

            int soDienMoi = Integer.parseInt(strDienMoi);
            int soNuocMoi = Integer.parseInt(strNuocMoi);

            if (soDienMoi < soDienCu || soNuocMoi < soNuocCu) {
                Toast.makeText(this, "Số mới không được nhỏ hơn số cũ!", Toast.LENGTH_SHORT).show();
                return;
            }

            DienNuocRequest request = new DienNuocRequest(maPhong, thang, nam, soDienCu, soDienMoi, soNuocCu, soNuocMoi);

            ApiService apiService = RetrofitClient.getApiService();
            apiService.luuChiSoDienNuoc(request).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(QuanLyPhongActivity.this, "Chốt đơn thành công!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(QuanLyPhongActivity.this, "Lỗi server: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(QuanLyPhongActivity.this, "Mất mạng rồi sếp ơi!", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }
}