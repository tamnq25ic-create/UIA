package com.uiadorms.activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uiadorms.R;
import com.uiadorms.adapter.SuCoAdapter;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.SuaChua;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DanhSachSuCoActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SuCoAdapter adapter;
    private List<SuaChua> danhSachSuCo = new ArrayList<>(); // Khởi tạo sẵn tránh Null
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_danh_sach_su_co);

        // 1. Ánh xạ View
        recyclerView = findViewById(R.id.recycler_view_su_co);
        btnBack = findViewById(R.id.btn_back);

        // QUAN TRỌNG: Thiết lập LayoutManager và Adapter ngay từ đầu
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Khởi tạo Adapter với List rỗng trước để tránh lỗi RecyclerView
        setupAdapter();

        btnBack.setOnClickListener(v -> finish());

        // 3. Gọi API
        loadDataFromServer();
    }

    private void setupAdapter() {
        adapter = new SuCoAdapter(danhSachSuCo, (suCo, position) -> {
            // Xử lý khi bấm nút "Đã sửa xong"
            xuLyHoanThanhSuCo(suCo, position);
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadDataFromServer() {
        ApiService apiService = RetrofitClient.getApiService();

        // Truyền 0 để Servlet hiểu là lấy toàn bộ danh sách
        apiService.getDanhSachSuCo(0).enqueue(new Callback<List<SuaChua>>() {
            @Override
            public void onResponse(Call<List<SuaChua>> call, Response<List<SuaChua>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SuaChua> data = response.body();
                    Log.d("ADMIN_LOAD", "Thành công! Số lượng: " + data.size());

                    danhSachSuCo.clear();
                    danhSachSuCo.addAll(data);
                    adapter.notifyDataSetChanged();
                } else {
                    // Nếu vẫn lỗi 400, sếp kiểm tra xem Servlet đã được Build lại chưa
                    Log.e("ADMIN_LOAD", "Lỗi: " + response.code());
                    Toast.makeText(DanhSachSuCoActivity.this, "Server từ chối (400). Check lại maTK!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<SuaChua>> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    private void xuLyHoanThanhSuCo(SuaChua suCo, int position) {
        // [SAU NÀY SẾP CODE THÊM API UPDATE TRẠNG THÁI Ở ĐÂY]
        // Tạm thời xóa trên giao diện để Admin thấy kết quả ngay
        danhSachSuCo.remove(position);
        adapter.notifyItemRemoved(position);
        adapter.notifyItemRangeChanged(position, danhSachSuCo.size());

        Toast.makeText(this, "Đã xử lý xong sự cố #" + suCo.getMaSC(), Toast.LENGTH_SHORT).show();
    }
}