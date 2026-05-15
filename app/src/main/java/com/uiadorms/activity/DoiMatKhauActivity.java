package com.uiadorms.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DoiMatKhauActivity extends AppCompatActivity {

    private EditText edtOldPass, edtNewPass, edtConfirmPass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doi_mat_khau);

        // 1. Ánh xạ các View từ file XML
        edtOldPass = findViewById(R.id.edt_old_password);
        edtNewPass = findViewById(R.id.edt_new_password);
        edtConfirmPass = findViewById(R.id.edt_confirm_password);

        // 2. Xử lý nút Quay lại
        findViewById(R.id.btn_back_changepw).setOnClickListener(v -> finish());

        // 3. Xử lý nút Xác nhận đổi mật khẩu
        findViewById(R.id.btn_confirm_change).setOnClickListener(v -> handlePasswordChange());
    }

    private void handlePasswordChange() {
        String oldPass = edtOldPass.getText().toString().trim();
        String newPass = edtNewPass.getText().toString().trim();
        String confirmPass = edtConfirmPass.getText().toString().trim();

        // 4. Kiểm tra rỗng và độ dài
        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPass.length() < 6) {
            Toast.makeText(this, "Mật khẩu mới phải từ 6 ký tự trở lên!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, "Mật khẩu nhập lại không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 5. CHỈ lấy MaTK từ SharedPreferences (bỏ việc so sánh mật khẩu cũ ở máy)
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);
        int maTK = pref.getInt("MaTK", -1);
        Toast.makeText(this, "Mã TK đang gửi lên là: " + maTK, Toast.LENGTH_LONG).show(); // Thêm dòng này

        // 6. Gọi API đẩy thẳng cả mk cũ và mk mới lên Server để Database soi
        ApiService apiService = RetrofitClient.getApiService();
        apiService.doiMatKhau("change_pass", maTK, oldPass, newPass).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    // Update thành công CSDL -> Cập nhật luôn mật khẩu mới vào máy cho đồng bộ
                    pref.edit().putString("MatKhau", newPass).apply();

                    Toast.makeText(DoiMatKhauActivity.this, "Đổi mật khẩu thành công! 🔑", Toast.LENGTH_LONG).show();
                    finish(); // Đóng màn hình đổi mật khẩu
                }
                else if (response.code() == 400) {
                    // Bắt đúng cái mã lỗi 400 mà nãy anh em mình setup bên Servlet
                    Toast.makeText(DoiMatKhauActivity.this, "Mật khẩu hiện tại không đúng!", Toast.LENGTH_SHORT).show();
                }
                else {
                    Toast.makeText(DoiMatKhauActivity.this, "Lỗi server! Mã: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(DoiMatKhauActivity.this, "Không thể kết nối đến máy chủ!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}