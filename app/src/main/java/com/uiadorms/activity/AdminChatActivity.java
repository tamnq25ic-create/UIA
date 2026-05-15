package com.uiadorms.activity;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView; // Tui thêm import cái này
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uiadorms.R;
import com.uiadorms.adapter.ChatAdapter;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.ChatMessage;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminChatActivity extends AppCompatActivity {

    private RecyclerView rvChat;
    private EditText edtMessage;
    private ImageButton btnSend;

    // Tui thêm biến TextView tên khách
    private TextView txtTenKhach;

    private ChatAdapter adapter;
    private List<ChatMessage> messageList;

    // ID và Tên khách
    private int maTKKhach;
    private String tenKhach;

    // API
    private ApiService apiService;

    // Auto refresh
    private Handler autoRefreshHandler;
    private Runnable refreshRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_chat);

        // =========================
        // NHẬN USER_ID VÀ TÊN KHÁCH
        // =========================
        maTKKhach = getIntent().getIntExtra("USER_ID", 0);

        // Tui thêm dòng lấy tên khách từ Intent
        tenKhach = getIntent().getStringExtra("TEN_KHACH");

        if (maTKKhach == 0) {

            Toast.makeText(
                    this,
                    "Không tìm thấy khách hàng!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // =========================
        // ÁNH XẠ VIEW
        // =========================
        rvChat = findViewById(R.id.rvChat);
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);

        // Tui thêm ánh xạ txtTenKhach
        txtTenKhach = findViewById(R.id.txtTenKhach);

        // =========================
        // GẮN TÊN LÊN HEADER
        // =========================
        if (tenKhach != null && !tenKhach.trim().isEmpty()) {
            txtTenKhach.setText(tenKhach);
        } else {
            // Lỡ bên Inbox chưa gửi tên thì nó vẫn hiện mã ID tạm cho đỡ lỗi
            txtTenKhach.setText("Khách hàng #" + maTKKhach);
        }

        // =========================
        // KHỞI TẠO API
        // =========================
        apiService = RetrofitClient.getApiService();

        // =========================
        // SETUP RECYCLERVIEW
        // =========================
        messageList = new ArrayList<>();

        adapter = new ChatAdapter(messageList);

        LinearLayoutManager layoutManager =
                new LinearLayoutManager(this);

        layoutManager.setStackFromEnd(true);

        rvChat.setLayoutManager(layoutManager);
        rvChat.setAdapter(adapter);

        // =========================
        // LOAD TIN NHẮN
        // =========================
        loadMessages();

        // =========================
        // CLICK GỬI
        // =========================
        btnSend.setOnClickListener(v -> {

            String content =
                    edtMessage.getText()
                            .toString()
                            .trim();

            if (!content.isEmpty()) {

                sendMessageAsAdmin(content);
            }
        });

        // =========================
        // AUTO REFRESH
        // =========================
        autoRefreshHandler =
                new Handler(Looper.getMainLooper());

        startAutoRefresh();
    }

    // =========================
    // LOAD TIN NHẮN
    // =========================
    private void loadMessages() {

        apiService.getMessages(maTKKhach)
                .enqueue(new Callback<List<ChatMessage>>() {

                    @Override
                    public void onResponse(
                            Call<List<ChatMessage>> call,
                            Response<List<ChatMessage>> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            messageList.clear();

                            messageList.addAll(
                                    response.body()
                            );

                            adapter.notifyDataSetChanged();

                            if (messageList.size() > 0) {

                                rvChat.scrollToPosition(
                                        messageList.size() - 1
                                );
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<ChatMessage>> call,
                            Throwable t) {

                        Toast.makeText(
                                AdminChatActivity.this,
                                "Lỗi tải tin nhắn!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // =========================
    // ADMIN GỬI TIN NHẮN
    // =========================
    private void sendMessageAsAdmin(String content) {

        apiService.sendMessage(
                        maTKKhach,
                        content,
                        true
                )
                .enqueue(new Callback<ResponseBody>() {

                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response) {

                        if (response.isSuccessful()) {

                            edtMessage.setText("");

                            loadMessages();

                        } else {

                            Toast.makeText(
                                    AdminChatActivity.this,
                                    "Gửi thất bại!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t) {

                        Toast.makeText(
                                AdminChatActivity.this,
                                "Lỗi kết nối!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // =========================
    // AUTO REFRESH
    // =========================
    private void startAutoRefresh() {

        refreshRunnable = new Runnable() {
            @Override
            public void run() {

                loadMessages();

                autoRefreshHandler.postDelayed(
                        this,
                        3000
                );
            }
        };

        autoRefreshHandler.post(refreshRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (autoRefreshHandler != null
                && refreshRunnable != null) {

            autoRefreshHandler.removeCallbacks(
                    refreshRunnable
            );
        }
    }
}