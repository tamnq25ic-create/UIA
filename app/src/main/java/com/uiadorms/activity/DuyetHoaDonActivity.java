package com.uiadorms.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.uiadorms.R;
import com.uiadorms.adapter.DuyetAdapter;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.Invoice;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DuyetHoaDonActivity extends AppCompatActivity {

    private RecyclerView rvDuyet;
    private TextView tvEmpty;
    private DuyetAdapter adapter;

    private List<Invoice> listTatCaHoaDon;
    private List<Invoice> listHienThi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_duyet_hoa_don);

        // 1. Ánh xạ View
        rvDuyet = findViewById(R.id.rv_danh_sach_duyet);
        tvEmpty = findViewById(R.id.tv_empty_duyet);
        ImageView btnBack = findViewById(R.id.btn_back_duyet);
        TabLayout tabLayout = findViewById(R.id.tab_layout_duyet);

        btnBack.setOnClickListener(v -> finish());

        // 2. Setup RecyclerView
        rvDuyet.setLayoutManager(new LinearLayoutManager(this));
        listTatCaHoaDon = new ArrayList<>();
        listHienThi = new ArrayList<>();

        // TRUYỀN INTERFACE LẮNG NGHE SỰ KIỆN TỪ ADAPTER
        adapter = new DuyetAdapter(listHienThi, new DuyetAdapter.OnDuyetClickListener() {
            @Override
            public void onXacNhan(Invoice inv) {
                RetrofitClient.getApiService().xacNhanThanhToan(inv.getMaHD()).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(DuyetHoaDonActivity.this, "✅ Lúa đã về kho Boss ơi!", Toast.LENGTH_SHORT).show();
                            loadDanhSachTuAPI(); // F5 lại danh sách
                        } else {
                            Toast.makeText(DuyetHoaDonActivity.this, "Lỗi khi duyệt!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Toast.makeText(DuyetHoaDonActivity.this, "Lỗi mạng!", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onNhacNho(Invoice inv) {
                Toast.makeText(DuyetHoaDonActivity.this, "Đã hú còi nhắc nhở phòng " + inv.getMaPhong() + "!", Toast.LENGTH_SHORT).show();
            }

            // 🌟 MỚI THÊM: SỰ KIỆN XEM CHI TIẾT HÓA ĐƠN
            @Override
            public void onXemChiTiet(Invoice inv) {
                Intent intent = new Intent(DuyetHoaDonActivity.this, ChiTietHoaDonActivity.class);
                intent.putExtra("MAHD_KEY", inv.getMaHD());
                intent.putExtra("TEN_PHONG", "Phòng " + inv.getMaPhong()); // Nếu inv có getTenPhong() thì xài cái đó cho chuẩn
                startActivity(intent);
            }
        });

        rvDuyet.setAdapter(adapter);

        // 3. Setup Tabs
        tabLayout.addTab(tabLayout.newTab().setText("Chờ duyệt"));
        tabLayout.addTab(tabLayout.newTab().setText("Chưa nộp"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                locDanhSachTheoTab(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        // 4. Khởi chạy
        loadDanhSachTuAPI();
    }

    private void loadDanhSachTuAPI() {
        RetrofitClient.getApiService().getAllHoaDon().enqueue(new Callback<List<Invoice>>() {
            @Override
            public void onResponse(Call<List<Invoice>> call, Response<List<Invoice>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listTatCaHoaDon.clear();
                    listTatCaHoaDon.addAll(response.body());

                    TabLayout tabLayout = findViewById(R.id.tab_layout_duyet);
                    locDanhSachTheoTab(tabLayout.getSelectedTabPosition());
                }
            }

            @Override
            public void onFailure(Call<List<Invoice>> call, Throwable t) {
                Toast.makeText(DuyetHoaDonActivity.this, "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void locDanhSachTheoTab(int viTriTab) {
        listHienThi.clear();

        for (Invoice inv : listTatCaHoaDon) {
            String status = inv.getTrangThai();
            if (status == null) status = "";

            if (viTriTab == 0) {
                if (status.equalsIgnoreCase("Chờ xác nhận")) {
                    listHienThi.add(inv);
                }
            } else if (viTriTab == 1) {
                if (status.equalsIgnoreCase("Chưa thanh toán")) {
                    listHienThi.add(inv);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (listHienThi.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvDuyet.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvDuyet.setVisibility(View.VISIBLE);
        }
    }
}