package com.uiadorms.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.uiadorms.R;
import com.uiadorms.adapter.InboxAdapter;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.ChatMessage; // 1. ĐỔI SANG CHATMESSAGE

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminInboxActivity extends AppCompatActivity {

    private RecyclerView rvInbox;
    private SwipeRefreshLayout swipeRefresh;
    private InboxAdapter adapter;

    // 2. ĐỔI LIST SANG CHATMESSAGE
    private List<ChatMessage> listUsers;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_inbox);

        rvInbox = findViewById(R.id.rvInbox);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        apiService = RetrofitClient.getApiService();

        listUsers = new ArrayList<>();

        // 3. SETUP ADAPTER VỚI CHATMESSAGE
        adapter = new InboxAdapter(listUsers, user -> {
            // Kiểm tra ID trước khi chuyển trang để tránh lỗi "không có người"
            if (user.getMaTK() == 0) {
                Toast.makeText(this, "Dữ liệu người dùng lỗi!", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(AdminInboxActivity.this, AdminChatActivity.class);

            // GỬI USER ID (Phải khớp với USER_ID bên AdminChatActivity nhận)
            intent.putExtra("USER_ID", user.getMaTK());

            // GỬI TÊN HIỂN THỊ
            String tenHienThi = user.getTenKhach() + " - " + user.getTenPhong();
            intent.putExtra("TEN_KHACH", tenHienThi);

            startActivity(intent);
        });

        rvInbox.setLayoutManager(new LinearLayoutManager(this));
        rvInbox.setAdapter(adapter);

        loadInboxData();

        swipeRefresh.setOnRefreshListener(this::loadInboxData);
    }

    private void loadInboxData() {
        swipeRefresh.setRefreshing(true);

        // 4. GỌI API (Đảm bảo ApiService.getListChatUsers cũng trả về List<ChatMessage>)
        apiService.getListChatUsers().enqueue(new Callback<List<ChatMessage>>() {
            @Override
            public void onResponse(Call<List<ChatMessage>> call, Response<List<ChatMessage>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    listUsers.clear();
                    listUsers.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(AdminInboxActivity.this, "Không có tin nhắn nào", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ChatMessage>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Log.e("ADMIN_INBOX", "Lỗi: " + t.getMessage());
                Toast.makeText(AdminInboxActivity.this, "Lỗi kết nối!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInboxData();
    }
}