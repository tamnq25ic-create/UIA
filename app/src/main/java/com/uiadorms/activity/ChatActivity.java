package com.uiadorms.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uiadorms.R;
import com.uiadorms.adapter.ChatAdapter;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;
import com.uiadorms.model.ChatMessage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvChat;
    private ChatAdapter adapter;
    private List<ChatMessage> messageList;
    private EditText edtMessage;

    private ImageButton btnSend, btnAttach, btnCamera, btnCall, btnInfo, btnEmoji;
    private int maTK;

    private ActivityResultLauncher<Intent> pickImageLauncher;

    // --- BIẾN ĐỂ LÀM REALTIME (POLLING) ---
    private Handler chatHandler = new Handler(Looper.getMainLooper());
    private Runnable chatRunnable;
    private boolean isAutoScrolling = true; // Cho phép tự cuộn xuống đáy khi có tin mới

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // 1. Ánh xạ View
        Toolbar toolbar = findViewById(R.id.toolbar_chat);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvChat = findViewById(R.id.rv_chat);
        edtMessage = findViewById(R.id.edt_chat_message);
        btnSend = findViewById(R.id.btn_send_chat);
        btnAttach = findViewById(R.id.btn_attach);
        btnCamera = findViewById(R.id.btn_camera);
        btnCall = findViewById(R.id.btn_call);
        btnInfo = findViewById(R.id.btn_info);
        btnEmoji = findViewById(R.id.btn_emoji);

        // --- ĐÃ FIX LỖI: Lấy mã tài khoản (MaTK) từ SharedPrefs (Chữ M viết hoa) ---
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
        maTK = pref.getInt("MaTK", 0);

        if (maTK == 0) {
            Toast.makeText(this, "Lỗi: Không lấy được thông tin người dùng!", Toast.LENGTH_SHORT).show();
            Log.e("ChatActivity", "maTK đang bằng 0, kiểm tra lại SharedPreferences!");
        }

        // Setup RecyclerView
        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvChat.setLayoutManager(layoutManager);
        rvChat.setAdapter(adapter);

        // Bắt sự kiện cuộn
        rvChat.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (!recyclerView.canScrollVertically(1)) {
                    isAutoScrolling = true;
                } else {
                    isAutoScrolling = false;
                }
            }
        });

        // 2. CHỌN ẢNH VÀ GỬI LÊN SERVER
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            uploadImageToServer(imageUri);
                        }
                    }
                }
        );

        // 3. SỰ KIỆN NÚT BẤM (ĐÃ SỬA CỰC MƯỢT Ở ĐÂY)
        btnSend.setOnClickListener(v -> {
            String msg = edtMessage.getText().toString().trim();
            if (!msg.isEmpty()) {
                // Bước 1: Xóa ngay ô nhập liệu
                edtMessage.setText("");

                // Bước 2: Tạo tin nhắn ảo hiển thị lên màn hình NGAY LẬP TỨC
                ChatMessage tempMessage = new ChatMessage(maTK, msg, "", "Đang gửi...", false);
                messageList.add(tempMessage);

                // Báo cho Adapter cập nhật và cuộn xuống đáy ngay lập tức
                adapter.notifyItemInserted(messageList.size() - 1);
                rvChat.scrollToPosition(messageList.size() - 1);
                isAutoScrolling = true;

                // Bước 3: Đẩy dữ liệu lên Server ngầm bên dưới
                sendMessageBangAPI(msg);
            }
        });

        btnAttach.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(intent);
        });

        btnCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:0123456789"));
            startActivity(intent);
        });

        btnCamera.setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivity(intent);
        });

        // 4. KHỞI ĐỘNG VÒNG LẶP REALTIME FAKE
        startRealtimeChat();
    }

    // ================= XỬ LÝ AUTO UPDATE (REALTIME) =================
    private void startRealtimeChat() {
        chatRunnable = new Runnable() {
            @Override
            public void run() {
                if (maTK != 0) {
                    loadMessagesBangAPI();
                }
                chatHandler.postDelayed(this, 3000); // Cứ 3s gọi API 1 lần
            }
        };
        chatHandler.post(chatRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Xóa bộ đếm giờ khi tắt màn hình chat để tiết kiệm pin
        if (chatHandler != null && chatRunnable != null) {
            chatHandler.removeCallbacks(chatRunnable);
        }
    }

    // ================= CÁC HÀM GỌI API =================
    private void loadMessagesBangAPI() {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.getMessages(maTK).enqueue(new Callback<List<ChatMessage>>() {
            @Override
            public void onResponse(Call<List<ChatMessage>> call, Response<List<ChatMessage>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    messageList.clear();
                    messageList.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    // Sửa lại logic cuộn một chút: Nếu đang bật auto scroll thì ép nó xuống đáy luôn
                    if (isAutoScrolling && messageList.size() > 0) {
                        rvChat.scrollToPosition(messageList.size() - 1);
                    }
                }
            }
            @Override
            public void onFailure(Call<List<ChatMessage>> call, Throwable t) {
                Log.e("Chat", "Lỗi tải tin nhắn: " + t.getMessage());
            }
        });
    }

    private void sendMessageBangAPI(String content) {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.sendMessage(maTK, content, false).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d("ChatAPI", "Gửi thành công! Đang tải lại list...");
                    isAutoScrolling = true;
                    // Sau khi gửi thành công, tải lại list để cập nhật giờ giấc chuẩn từ server
                    loadMessagesBangAPI();
                } else {
                    // SERVER BÁO LỖI (Ví dụ lỗi 400, 500)
                    Log.e("ChatAPI", "Lỗi Server trả về code: " + response.code());
                    Toast.makeText(ChatActivity.this, "Lỗi Server: " + response.code(), Toast.LENGTH_SHORT).show();

                    // Xóa cái tin nhắn "Đang gửi..." bị kẹt đi
                    xoaTinNhanDangGui();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                // LỖI MẠNG HOẶC CHẾT API
                Log.e("ChatAPI", "Lỗi gửi API: " + t.getMessage());
                Toast.makeText(ChatActivity.this, "Không có mạng hoặc API sập!", Toast.LENGTH_SHORT).show();

                // Xóa cái tin nhắn "Đang gửi..." bị kẹt đi
                xoaTinNhanDangGui();
            }
        });
    }

    // Thêm cái hàm nhỏ này ngay bên dưới để nó đi dọn rác (xóa tin nhắn Đang gửi... nếu bị lỗi)
    private void xoaTinNhanDangGui() {
        if (messageList.size() > 0) {
            int lastIndex = messageList.size() - 1;
            if (messageList.get(lastIndex).getTime().equals("Đang gửi...")) {
                messageList.remove(lastIndex);
                adapter.notifyItemRemoved(lastIndex);
            }
        }
    }

    private void uploadImageToServer(Uri imageUri) {
        File file = new File(getRealPathFromURI(imageUri));
        if (!file.exists()) {
            Toast.makeText(this, "Không tìm thấy file ảnh!", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("image", file.getName(), requestFile);
        RequestBody maTKBody = RequestBody.create(MediaType.parse("multipart/form-data"), String.valueOf(maTK));

        Toast.makeText(this, "Đang gửi ảnh...", Toast.LENGTH_SHORT).show();

        ApiService apiService = RetrofitClient.getApiService();
        apiService.sendImageMessage(maTKBody, body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    isAutoScrolling = true;
                    loadMessagesBangAPI();
                } else {
                    Toast.makeText(ChatActivity.this, "Lỗi upload ảnh", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(ChatActivity.this, "Lỗi mạng khi gửi ảnh", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = { MediaStore.Images.Media.DATA };
        Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor == null) return contentUri.getPath();
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String result = cursor.getString(column_index);
        cursor.close();
        return result;
    }
}