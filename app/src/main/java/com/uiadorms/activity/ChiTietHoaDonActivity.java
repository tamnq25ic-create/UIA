package com.uiadorms.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.uiadorms.R;
import com.uiadorms.adapter.ChiTietAdapter;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.ChiTietHoaDon;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChiTietHoaDonActivity extends AppCompatActivity {
    private RecyclerView rvDetails;
    private TextView tvTitle;
    private int maHDHienTai; // Lưu lại mã HĐ để dùng cho lúc tải lại danh sách và thêm phụ phí

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chi_tiet_hoa_don);

        // 1. Ánh xạ View
        rvDetails = findViewById(R.id.rv_details);
        tvTitle = findViewById(R.id.tv_detail_title);
        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        MaterialButton btnThemPhuPhi = findViewById(R.id.btn_them_phu_phi);

        // 2. Setup Toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // 3. Lấy dữ liệu từ Intent
        maHDHienTai = getIntent().getIntExtra("MAHD_KEY", 0);
        String tenPhong = getIntent().getStringExtra("TEN_PHONG");

        if (tenPhong != null) {
            tvTitle.setText("Chi tiết " + tenPhong);
        }

        // 4. Setup RecyclerView
        rvDetails.setLayoutManager(new LinearLayoutManager(this));

        // 5. Gắn sự kiện cho nút Thêm Phụ Phí
        btnThemPhuPhi.setOnClickListener(v -> hienThiDialogThemPhuPhi());

        // 6. Lần đầu mở app thì gọi hàm tải dữ liệu
        loadChiTietHoaDon();
    }

    // 🌟 ĐÃ TÁCH HÀM RIÊNG ĐỂ DỄ DÀNG GỌI LẠI KHI CẦN F5 DANH SÁCH
    private void loadChiTietHoaDon() {
        RetrofitClient.getApiService().getChiTietHoaDon(maHDHienTai).enqueue(new Callback<List<ChiTietHoaDon>>() {
            @Override
            public void onResponse(Call<List<ChiTietHoaDon>> call, Response<List<ChiTietHoaDon>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ChiTietAdapter adapter = new ChiTietAdapter(response.body());
                    rvDetails.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<ChiTietHoaDon>> call, Throwable t) {
                Toast.makeText(ChiTietHoaDonActivity.this, "Lỗi tải chi tiết!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🌟 HÀM HIỂN THỊ POPUP NHẬP PHỤ PHÍ VÀ BẮN API
    private void hienThiDialogThemPhuPhi() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("➕ Thêm Phụ Phí");

        // Tạo Layout chứa 2 ô nhập liệu
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        // Ô nhập Lý do
        final EditText inputLyDo = new EditText(this);
        inputLyDo.setHint("Nhập lý do (VD: Phạt ồn ào, gửi xe...)");
        layout.addView(inputLyDo);

        // Ô nhập Số tiền
        final EditText inputTien = new EditText(this);
        inputTien.setHint("Nhập số tiền (VNĐ)");
        inputTien.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(inputTien);

        builder.setView(layout);

        // Xử lý khi bấm nút "Thêm"
        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String lyDo = inputLyDo.getText().toString().trim();
            String tienStr = inputTien.getText().toString().trim();

            if (!lyDo.isEmpty() && !tienStr.isEmpty()) {
                double soTien = Double.parseDouble(tienStr);

                // 1. Khởi tạo đối tượng Phụ Phí
                ChiTietHoaDon phuPhiMoi = new ChiTietHoaDon();
                phuPhiMoi.setMaHD(maHDHienTai);
                phuPhiMoi.setLoaiKhoanThu("Phụ phí: " + lyDo);
                phuPhiMoi.setThanhTien(soTien);
                // Mấy cái chỉ số cũ/mới để null là chuẩn bài

                // 2. Bắn sang Eclipse lưu vào Database
                RetrofitClient.getApiService().themChiTietPhuPhi(phuPhiMoi).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ChiTietHoaDonActivity.this, "Đã chốt thêm phụ phí!", Toast.LENGTH_SHORT).show();

                            // 3. F5 lại danh sách ngay lập tức để thẻ mới tự động xuất hiện
                            loadChiTietHoaDon();
                        } else {
                            Toast.makeText(ChiTietHoaDonActivity.this, "Lỗi khi thêm phụ phí!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Toast.makeText(ChiTietHoaDonActivity.this, "Rớt mạng rồi Boss ơi!", Toast.LENGTH_SHORT).show();
                    }
                });

            } else {
                Toast.makeText(this, "Sếp nhập thiếu thông tin rồi kìa!", Toast.LENGTH_SHORT).show();
            }
        });

        // Xử lý khi bấm Hủy
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());

        builder.show();
    }
}