package com.uiadorms.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.uiadorms.R;
import com.uiadorms.api.ApiService;
import com.uiadorms.api.RetrofitClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BaoSuCoActivity extends AppCompatActivity {

    private TextInputEditText edtMoTa; // Sửa thành TextInputEditText cho đúng kiểu XML
    private Button btnSubmit;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bao_su_co);

        Toolbar toolbar = findViewById(R.id.toolbar_baosuco);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // CHỈ ÁNH XẠ NHỮNG GÌ CÓ TRONG XML
        edtMoTa = findViewById(R.id.edt_mo_ta);
        btnSubmit = findViewById(R.id.btn_submit_su_co);
        progressBar = findViewById(R.id.pb_baosuco);

        btnSubmit.setOnClickListener(v -> {
            String moTa = edtMoTa.getText().toString().trim();
            if (moTa.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mô tả sự cố!", Toast.LENGTH_SHORT).show();
                return;
            }
            guiBaoCaoBangAPI(moTa);
        });
    }

    private void guiBaoCaoBangAPI(String moTa) {
        // Lấy thông tin từ SharedPreferences
        SharedPreferences pref = getSharedPreferences("USER_DATA", MODE_PRIVATE);

        // SỬA CHỖ NÀY: Thay "maTK" thành "MaTK" cho khớp với LoginActivity sếp vừa gửi
        int maTK = pref.getInt("MaTK", 0);

        if (maTK == 0) {
            // Log ra để sếp tự kiểm chứng trong Logcat
            Log.e("DEBUG_SUCO", "Khong tim thay MaTK trong tui USER_DATA");
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin tài khoản!", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        // Gán tiêu đề mặc định vì XML không có ô nhập tiêu đề
        String tieuDe = "Sự cố phòng trọ";

        ApiService apiService = RetrofitClient.getApiService();
        Call<ResponseBody> call = apiService.guiBaoSuCo(maTK, tieuDe, moTa);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);

                if (response.isSuccessful()) {
                    Toast.makeText(BaoSuCoActivity.this, "Gửi báo cáo thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(BaoSuCoActivity.this, "Gửi thất bại (Lỗi " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                Toast.makeText(BaoSuCoActivity.this, "Lỗi kết nối Server!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}