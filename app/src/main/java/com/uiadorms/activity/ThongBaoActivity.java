package com.uiadorms.activity;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.uiadorms.R;

public class ThongBaoActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Nếu chưa có layout activity_thong_bao, tạm thời để cái layout trống
        setContentView(R.layout.activity_user); // Dùng tạm để không crash
        Toast.makeText(this, "Thông báo đang được cập nhật", Toast.LENGTH_SHORT).show();
    }
}