package com.uiadorms.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.app.AlertDialog; // Thêm thư viện hộp thoại

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper; // Thêm thư viện Vuốt
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.uiadorms.R;
import com.uiadorms.adapter.HopDongAdapter;
import com.uiadorms.api.ApiService;
import com.uiadorms.model.HopDong;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class QuanLyHopDongActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HopDongAdapter adapter;
    private List<HopDong> listHopDong;
    private ApiService apiService;

    // Các View VIP PRO MAX
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout layoutEmptyState;
    private ExtendedFloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_hop_dong);

        // 1. Ánh xạ View
        recyclerView = findViewById(R.id.recycler_hop_dong);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        fabAdd = findViewById(R.id.fab_add_hop_dong);

        // 2. Cấu hình RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        listHopDong = new ArrayList<>();
        adapter = new HopDongAdapter(listHopDong);
        recyclerView.setAdapter(adapter);

        // Tính năng xịn: Tự động thụt nút FAB khi cuộn danh sách
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0 && fabAdd.isExtended()) {
                    fabAdd.shrink(); // Cuộn xuống: Thu nhỏ thành icon
                } else if (dy < 0 && !fabAdd.isExtended()) {
                    fabAdd.extend(); // Cuộn lên: Mở rộng ra có chữ
                }
            }
        });

        // 3. Khởi tạo Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.137.1:8888/TroUIA/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        // ==========================================
        // KHỞI ĐỘNG TÍNH NĂNG VUỐT XÓA Ở ĐÂY
        // ==========================================
        setupSwipeToDelete();

        // 4. Bắt sự kiện
        // Vuốt từ trên xuống để làm mới danh sách
        swipeRefreshLayout.setOnRefreshListener(this::loadDataFromServer);

        // Bấm nút Thêm
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(QuanLyHopDongActivity.this, ThemHopDongActivity.class);
            startActivity(intent);
        });
    }

    // Dùng onResume để cứ mỗi lần chuyển về màn này là nó tự auto-refresh
    @Override
    protected void onResume() {
        super.onResume();
        loadDataFromServer();
    }

    private void loadDataFromServer() {
        // Bật icon xoay xoay báo hiệu đang load
        swipeRefreshLayout.setRefreshing(true);

        apiService.getAllHopDong().enqueue(new Callback<List<HopDong>>() {
            @Override
            public void onResponse(@NonNull Call<List<HopDong>> call, @NonNull Response<List<HopDong>> response) {
                // Load xong thì tắt cái icon xoay xoay đi
                swipeRefreshLayout.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    listHopDong.clear();
                    listHopDong.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    // CÓ DỮ LIỆU: Hiện danh sách, Ẩn màn hình trống
                    layoutEmptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                } else {
                    listHopDong.clear();
                    adapter.notifyDataSetChanged();

                    // KHÔNG CÓ DỮ LIỆU: Ẩn danh sách, Hiện màn hình trống
                    layoutEmptyState.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<HopDong>> call, @NonNull Throwable t) {
                // Lỗi mạng cũng phải tắt icon xoay xoay
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(QuanLyHopDongActivity.this, "Lỗi kết nối mạng!", Toast.LENGTH_SHORT).show();

                // Lỗi thì cho hiện màn hình trống luôn cho nó đẹp
                listHopDong.clear();
                adapter.notifyDataSetChanged();
                layoutEmptyState.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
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
                HopDong hopDongXoa = listHopDong.get(position);

                // Hiển thị hộp thoại xác nhận
                new AlertDialog.Builder(QuanLyHopDongActivity.this)
                        .setTitle("Cảnh báo xóa")
                        .setMessage("Sếp có chắc chắn muốn xóa Hợp Đồng mã " + hopDongXoa.getMaHopDong() + " không?")
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .setCancelable(false)
                        .setPositiveButton("Xóa luôn!", (dialog, which) -> {
                            // Người dùng xác nhận xóa -> Gọi API Retrofit
                            // LƯU Ý: Giả sử API trả về kiểu String hoặc Boolean báo thành công
                            // Gọi API Retrofit (Đã sửa String thành ResponseBody đồng bộ với ApiService)
                            apiService.deleteHopDong(hopDongXoa.getMaHopDong()).enqueue(new Callback<ResponseBody>() {
                                @Override
                                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                                    if (response.isSuccessful()) {
                                        Toast.makeText(QuanLyHopDongActivity.this, "Đã xóa thành công!", Toast.LENGTH_SHORT).show();
                                        // Xóa mượt trên màn hình
                                        listHopDong.remove(position);
                                        adapter.notifyItemRemoved(position);

                                        // Nếu xóa xong mà danh sách rỗng thì hiện màn hình trống
                                        if (listHopDong.isEmpty()) {
                                            layoutEmptyState.setVisibility(View.VISIBLE);
                                            recyclerView.setVisibility(View.GONE);
                                        }
                                    } else {
                                        // Lỗi logic từ Server
                                        Toast.makeText(QuanLyHopDongActivity.this, "Không thể xóa! Có thể do còn hóa đơn ràng buộc.", Toast.LENGTH_LONG).show();
                                        adapter.notifyItemChanged(position); // Cho cái view nảy về chỗ cũ
                                    }
                                }

                                @Override
                                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                                    Toast.makeText(QuanLyHopDongActivity.this, "Lỗi mạng, xóa thất bại!", Toast.LENGTH_SHORT).show();
                                    adapter.notifyItemChanged(position); // Lỗi mạng cũng nảy view về chỗ cũ
                                }
                            });
                        })
                        .setNegativeButton("Vuốt nhầm", (dialog, which) -> {
                            // Vuốt nhầm -> nảy view về lại chỗ cũ
                            adapter.notifyItemChanged(position);
                        })
                        .show();
            }
        };

        new ItemTouchHelper(simpleItemTouchCallback).attachToRecyclerView(recyclerView);
    }
}