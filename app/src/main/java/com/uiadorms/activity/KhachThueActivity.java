package com.uiadorms.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.uiadorms.R;
import com.uiadorms.adapter.KhachThueAdapter;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.KhachThue;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KhachThueActivity extends AppCompatActivity {

    private RecyclerView rvKhachThue;
    private KhachThueAdapter adapter;
    private List<KhachThue> listKhach;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_khach_thue);

        // 1. Ánh xạ
        rvKhachThue = findViewById(R.id.rv_tenant_list);
        ImageView btnBack = findViewById(R.id.btn_back);
        MaterialCardView btnAddKhach = findViewById(R.id.btn_add_tenant);

        // Setup RecyclerView
        rvKhachThue.setLayoutManager(new LinearLayoutManager(this));
        listKhach = new ArrayList<>();
        adapter = new KhachThueAdapter(listKhach);
        rvKhachThue.setAdapter(adapter);

        // Nút quay lại
        btnBack.setOnClickListener(v -> finish());

        // 2. Gắn sự kiện cho nút + (Bay sang trang Thêm Khách)
        btnAddKhach.setOnClickListener(v -> {
            Intent intent = new Intent(KhachThueActivity.this, ThemKhachThueActivity.class);
            startActivity(intent);
        });

        // ==========================================
        // GỌI TÍNH NĂNG VUỐT XÓA TẠI ĐÂY
        // ==========================================
        setupSwipeToDelete();

        // 🚨 ĐÃ XÓA fetchDataFromServer() Ở ĐÂY ĐỂ TRÁNH GỌI API 2 LẦN
    }

    // 💡 TẤT CẢ GIAO PHÓ CHO ONRESUME: Mở màn hình lên là tự động F5 danh sách!
    @Override
    protected void onResume() {
        super.onResume();
        fetchDataFromServer();
    }

    private void fetchDataFromServer() {
        RetrofitClient.getApiService().getDanhSachKhach().enqueue(new Callback<List<KhachThue>>() {
            @Override
            public void onResponse(@NonNull Call<List<KhachThue>> call, @NonNull Response<List<KhachThue>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listKhach.clear();
                    listKhach.addAll(response.body());
                    adapter.notifyDataSetChanged(); // F5 lại giao diện list
                    Log.d("API_SUCCESS", "Đã lấy được " + listKhach.size() + " khách");
                } else {
                    Toast.makeText(KhachThueActivity.this, "Server trả lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<KhachThue>> call, @NonNull Throwable t) {
                Log.e("API_ERROR", "Lỗi kết nối: " + t.getMessage());
                Toast.makeText(KhachThueActivity.this, "Không kết nối được Server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==========================================
    // HÀM XỬ LÝ VUỐT ĐỂ XÓA VÀ GỌI API
    // ==========================================
    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback simpleItemTouchCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                KhachThue khachXoa = listKhach.get(position);

                new AlertDialog.Builder(KhachThueActivity.this)
                        .setTitle("Cảnh báo")
                        .setMessage("Sếp có chắc chắn muốn xóa khách " + khachXoa.getTenKhach() + " không? Xóa là bay luôn tài khoản đó!")
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .setCancelable(false)
                        .setPositiveButton("Xóa luôn!", (dialog, which) -> {

                            RetrofitClient.getApiService().deleteKhachThue(khachXoa.getMaKhach()).enqueue(new Callback<ResponseBody>() {
                                @Override
                                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                                    if (response.isSuccessful()) {
                                        Toast.makeText(KhachThueActivity.this, "Đã xóa thành công!", Toast.LENGTH_SHORT).show();
                                        listKhach.remove(position);
                                        adapter.notifyItemRemoved(position);
                                    } else {
                                        Toast.makeText(KhachThueActivity.this, "Không thể xóa! Khách này đang có Hợp đồng hoặc Hóa đơn.", Toast.LENGTH_LONG).show();
                                        adapter.notifyItemChanged(position); // Nảy về chỗ cũ
                                    }
                                }

                                @Override
                                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                                    Toast.makeText(KhachThueActivity.this, "Lỗi mạng, xóa thất bại!", Toast.LENGTH_SHORT).show();
                                    adapter.notifyItemChanged(position); // Nảy về chỗ cũ
                                }
                            });
                        })
                        .setNegativeButton("Hủy", (dialog, which) -> {
                            adapter.notifyItemChanged(position);
                        })
                        .show();
            }
        };

        new ItemTouchHelper(simpleItemTouchCallback).attachToRecyclerView(rvKhachThue);
    }
}