package com.uiadorms.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.model.HopDong;
import com.uiadorms.model.KhachThue;
import com.uiadorms.model.Phong;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ThemHopDongActivity extends AppCompatActivity {

    private AutoCompleteTextView spinKhach, spinPhong;
    // THÊM: etNgayVaoO và etNgayHetHan
    private TextInputEditText etTienCoc, etNgayBD, etNgayVaoO, etNgayHetHan;
    private Button btnSave;

    private ApiService apiService;
    private List<KhachThue> listKhach = new ArrayList<>();
    private List<Phong> listPhongTrong = new ArrayList<>();

    private int selectedMaKhach = -1;
    private int selectedMaPhong = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_hop_dong);

        // 1. Ánh xạ (Đã thêm 2 ô ngày mới)
        spinKhach = findViewById(R.id.spinner_khach_thue);
        spinPhong = findViewById(R.id.spinner_phong);
        etTienCoc = findViewById(R.id.et_tien_coc);
        etNgayBD = findViewById(R.id.et_ngay_bat_dau);
        etNgayVaoO = findViewById(R.id.et_ngay_vao_o);       // Ánh xạ ô mới 1
        etNgayHetHan = findViewById(R.id.et_ngay_het_han);   // Ánh xạ ô mới 2
        btnSave = findViewById(R.id.btn_tao_hop_dong);

        // 2. Khởi tạo Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.137.1:8888/TroUIA/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        loadDataSpinners();

        // 3. Sự kiện chọn ngày (Dùng chung 1 hàm cho chuyên nghiệp)
        etNgayBD.setOnClickListener(v -> showDatePicker(etNgayBD));
        etNgayVaoO.setOnClickListener(v -> showDatePicker(etNgayVaoO));
        etNgayHetHan.setOnClickListener(v -> showDatePicker(etNgayHetHan));

        btnSave.setOnClickListener(v -> saveContract());
    }

    // Hàm chọn ngày dùng chung
    private void showDatePicker(TextInputEditText editText) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
            editText.setText(date);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadDataSpinners() {
        // Load Khách Thuê
        apiService.getDanhSachKhach().enqueue(new Callback<List<KhachThue>>() {
            @Override
            public void onResponse(Call<List<KhachThue>> call, Response<List<KhachThue>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listKhach = response.body();
                    List<String> names = new ArrayList<>();
                    for (KhachThue k : listKhach) names.add(k.getTenKhach());
                    spinKhach.setAdapter(new ArrayAdapter<>(ThemHopDongActivity.this, android.R.layout.simple_dropdown_item_1line, names));
                }
            }
            @Override public void onFailure(Call<List<KhachThue>> call, Throwable t) {}
        });

        // Load Phòng Trống
        apiService.getAllPhong().enqueue(new Callback<List<Phong>>() {
            @Override
            public void onResponse(Call<List<Phong>> call, Response<List<Phong>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listPhongTrong.clear();
                    List<String> pNames = new ArrayList<>();
                    for (Phong p : response.body()) {
                        if (p.getTrangThai() != null && (p.getTrangThai().contains("Tr") || p.getTrangThai().contains("Trống"))) {
                            listPhongTrong.add(p);
                            pNames.add(p.getTenPhong());
                        }
                    }
                    spinPhong.setAdapter(new ArrayAdapter<>(ThemHopDongActivity.this, android.R.layout.simple_dropdown_item_1line, pNames));
                }
            }
            @Override public void onFailure(Call<List<Phong>> call, Throwable t) {}
        });

        spinKhach.setOnItemClickListener((parent, view, position, id) -> selectedMaKhach = listKhach.get(position).getMaKhach());
        spinPhong.setOnItemClickListener((parent, view, position, id) -> selectedMaPhong = listPhongTrong.get(position).getMaPhong());
    }

    private void saveContract() {
        // Kiểm tra dữ liệu đầu vào
        if (selectedMaKhach == -1 || selectedMaPhong == -1) {
            Toast.makeText(this, "Vui lòng chọn Khách và Phòng!", Toast.LENGTH_SHORT).show();
            return;
        }

        String tienCocStr = etTienCoc.getText().toString().trim();
        String ngayBDStr = etNgayBD.getText().toString().trim();
        String ngayVaoStr = etNgayVaoO.getText().toString().trim();
        String ngayHetStr = etNgayHetHan.getText().toString().trim();

        if (tienCocStr.isEmpty() || ngayBDStr.isEmpty() || ngayVaoStr.isEmpty() || ngayHetStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin ngày tháng và tiền cọc!", Toast.LENGTH_SHORT).show();
            return;
        }

        double tienCoc = Double.parseDouble(tienCocStr);

        // Tạo đối tượng Hợp Đồng và đóng gói
        HopDong hd = new HopDong();
        hd.setTienCoc(tienCoc);
        hd.setNgayKy(ngayBDStr);      // Ngày ký (Bắt đầu)
        hd.setNgayVaoO(ngayVaoStr);   // CỘT MỚI 1
        hd.setNgayHetHan(ngayHetStr); // CỘT MỚI 2
        hd.setTrangThai("Còn Hợp Đồng");

        // Gán Khách và Phòng (Object lồng nhau)
        KhachThue k = new KhachThue(); k.setMaKhach(selectedMaKhach);
        hd.setKhachThue(k);

        Phong p = new Phong(); p.setMaPhong(selectedMaPhong);
        hd.setPhong(p);

        // Gửi API
        apiService.addHopDong(hd).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ThemHopDongActivity.this, "Ký hợp đồng thành công!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(ThemHopDongActivity.this, "Lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ThemHopDongActivity.this, "Lỗi kết nối mạng!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}