package com.uiadorms.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.uiadorms.R;

public class CaiDatActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cai_dat);

        // 1. Nút Back (Quay lại màn hình trước)
        findViewById(R.id.btn_back_settings).setOnClickListener(v -> finish());

        // 2. Nút Mở màn hình đổi mật khẩu (ID: btn_open_change_pw)
        findViewById(R.id.btn_open_change_pw).setOnClickListener(v -> {
            Intent intent = new Intent(this, DoiMatKhauActivity.class);
            startActivity(intent);
        });


    }
}