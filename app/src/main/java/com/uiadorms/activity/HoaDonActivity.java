package com.uiadorms.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.bumptech.glide.Glide;
import com.uiadorms.R;
import com.uiadorms.adapter.InvoiceAdapter;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.Invoice;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HoaDonActivity extends AppCompatActivity {

    private RecyclerView rvInvoices;
    private TextView tvTotalUnpaid;
    private Button btnPayAll;
    private LinearLayout tvEmptyMessage;
    private int maPhong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice);

        // 1. ÁNH XẠ VIEW
        rvInvoices = findViewById(R.id.rv_invoices);
        tvTotalUnpaid = findViewById(R.id.tv_total_unpaid);
        btnPayAll = findViewById(R.id.btn_pay_all);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        Toolbar toolbar = findViewById(R.id.toolbar_invoice);

        // 2. CÀI ĐẶT TOOLBAR
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // 3. LẤY MÃ PHÒNG TỪ INTENT
        maPhong = getIntent().getIntExtra("MAPHONG_KEY", 0);

        // 4. CÀI ĐẶT RECYCLERVIEW
        rvInvoices.setLayoutManager(new LinearLayoutManager(this));

        // 5. LOAD DỮ LIỆU BAN ĐẦU
        loadInvoices();

        // 6. XỬ LÝ SỰ KIỆN NÚT THANH TOÁN NGAY BẰNG BOTTOM SHEET
        btnPayAll.setOnClickListener(v -> {
            if (maPhong == 0) {
                Toast.makeText(this, "Lỗi: Không tìm thấy mã phòng!", Toast.LENGTH_SHORT).show();
                return;
            }

            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
            View sheetView = getLayoutInflater().inflate(R.layout.payment_bottom_sheet, null);
            bottomSheetDialog.setContentView(sheetView);

            // Làm trong suốt cái nền mặc định để thấy góc bo tròn
            if (bottomSheetDialog.getWindow() != null) {
                bottomSheetDialog.getWindow().findViewById(com.google.android.material.R.id.design_bottom_sheet)
                        .setBackgroundResource(android.R.color.transparent);
            }

            // Ánh xạ ảnh QR
            ImageView imgQrCode = sheetView.findViewById(R.id.img_qr_code);

            // DÙNG GLIDE LOAD ẢNH TỪ LINK VIETQR VÀO ĐÂY
            String urlQrCode = "https://img.vietqr.io/image/MB-0777434635-compact.png";
            Glide.with(this)
                    .load(urlQrCode)
                    .into(imgQrCode);

            // Ánh xạ nút xác nhận
            Button btnConfirmPay = sheetView.findViewById(R.id.btn_confirm_pay);
            btnConfirmPay.setOnClickListener(view -> {
                bottomSheetDialog.dismiss(); // Tắt bảng vuốt đi
                thucHienThanhToan(); // Gọi API chờ xác nhận và nhảy sang Chat
            });

            bottomSheetDialog.show();
        });
    }

    private void thucHienThanhToan() {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.thanhToanHoaDon(maPhong).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    // Cập nhật giao diện nút ngay lập tức
                    btnPayAll.setText("Đang chờ duyệt...");
                    btnPayAll.setEnabled(false);
                    btnPayAll.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF9500"))); // Màu cam

                    // Hiện thông báo hướng dẫn gửi bill
                    new AlertDialog.Builder(HoaDonActivity.this)
                            .setTitle("Gửi yêu cầu thành công!")
                            .setMessage("Hệ thống đã ghi nhận yêu cầu. Vui lòng gửi ảnh biên lai chuyển khoản qua phần Nhắn tin để chủ trọ xác nhận nhanh nhất nhé!")
                            .setCancelable(false)
                            .setPositiveButton("Nhắn tin ngay", (d, w) -> {
                                Intent intent = new Intent(HoaDonActivity.this, ChatActivity.class);
                                startActivity(intent);
                                finish(); // Đóng trang hóa đơn
                            })
                            .setNegativeButton("Để sau", (d, w) -> {
                                d.dismiss();
                                loadInvoices(); // Load lại list để cập nhật trạng thái mới
                            })
                            .show();
                } else {
                    Toast.makeText(HoaDonActivity.this, "Lỗi xử lý phía máy chủ!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(HoaDonActivity.this, "Lỗi kết nối mạng!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadInvoices() {
        if (maPhong == 0) return;

        ApiService apiService = RetrofitClient.getApiService();
        apiService.getDienNuocByMaPhong(maPhong).enqueue(new Callback<List<Invoice>>() {
            @Override
            public void onResponse(Call<List<Invoice>> call, Response<List<Invoice>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Invoice> list = response.body();

                    if (list.isEmpty()) {
                        tvEmptyMessage.setVisibility(View.VISIBLE);
                        rvInvoices.setVisibility(View.GONE);
                        tvTotalUnpaid.setText("0đ");
                        btnPayAll.setVisibility(View.GONE);
                    } else {
                        tvEmptyMessage.setVisibility(View.GONE);
                        rvInvoices.setVisibility(View.VISIBLE);
                        btnPayAll.setVisibility(View.VISIBLE);

                        double tongNo = 0;
                        boolean dangChoDuyet = false;

                        for (Invoice inv : list) {
                            if (!inv.isPaid()) {
                                tongNo += inv.getTongTien();
                            }
                            if ("Chờ xác nhận".equals(inv.getTrangThai())) {
                                dangChoDuyet = true;
                            }
                        }

                        tvTotalUnpaid.setText(String.format(Locale.US, "%,.0fđ", tongNo));

                        if (dangChoDuyet || tongNo == 0) {
                            btnPayAll.setText(tongNo == 0 ? "Đã hoàn tất" : "Đang chờ duyệt...");
                            btnPayAll.setEnabled(false);
                            btnPayAll.setBackgroundTintList(ColorStateList.valueOf(
                                    tongNo == 0 ? Color.parseColor("#8E8E93") : Color.parseColor("#FF9500")
                            ));
                        } else {
                            btnPayAll.setText("Thanh toán ngay");
                            btnPayAll.setEnabled(true);
                            btnPayAll.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#00E676")));
                        }

                        // === ĐOẠN ĐÃ ĐƯỢC SỬA ĐỂ NHẢY SANG TRANG CHI TIẾT ===
                        InvoiceAdapter adapter = new InvoiceAdapter(list, invoice -> {
                            Intent intent = new Intent(HoaDonActivity.this, ChiTietHoaDonActivity.class);
                            intent.putExtra("MAHD_KEY", invoice.getMaHD());
                            intent.putExtra("TEN_PHONG", "Phòng " + invoice.getMaPhong());
                            startActivity(intent);
                        });
                        // ====================================================

                        rvInvoices.setAdapter(adapter);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Invoice>> call, Throwable t) {
                Toast.makeText(HoaDonActivity.this, "Không thể tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }
}