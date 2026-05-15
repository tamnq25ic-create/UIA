package com.uiadorms.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.uiadorms.R;
import com.uiadorms.model.KhachThue;

import java.util.List;

public class KhachThueAdapter extends RecyclerView.Adapter<KhachThueAdapter.KhachThueViewHolder> {

    private List<KhachThue> listKhach;

    public KhachThueAdapter(List<KhachThue> listKhach) {
        this.listKhach = listKhach;
    }

    @NonNull
    @Override
    public KhachThueViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Gọi giao diện của 1 dòng (item_khach_thue.xml)
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_khach_thue, parent, false);
        return new KhachThueViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KhachThueViewHolder holder, int position) {
        KhachThue khach = listKhach.get(position);

        if (khach == null) return;

        // 1. Tên khách (Lúc nào cũng hiện)
        holder.tvName.setText(khach.getTenKhach());

        // 2. Số điện thoại & CCCD (Ghép lại cho tiết kiệm diện tích)
        String thongTinLienHe = khach.getSoDienThoai() != null ? khach.getSoDienThoai() : "Chưa có SĐT";
        if (khach.getCccd() != null && !khach.getCccd().isEmpty()) {
            thongTinLienHe += " - CCCD: " + khach.getCccd();
        }
        holder.tvPhone.setText(thongTinLienHe);

        // 3. XỬ LÝ ẨN/HIỆN PHÒNG & TRẠNG THÁI
        // 🚨 SỬA LỖI Ở ĐÂY: Kiểm tra Object Phong thay vì Mã phòng
        if (khach.getPhong() != null) {
            holder.tvRoom.setVisibility(View.VISIBLE);
            holder.cardStatus.setVisibility(View.VISIBLE);

            // Lấy tên phòng trực tiếp từ Object Phong để hiển thị
            holder.tvRoom.setText("Phòng " + khach.getPhong().getTenPhong()); // (Hoặc getMaPhong() tùy model của sếp)

            holder.tvStatus.setText("ĐANG THUÊ");
            holder.tvStatus.setTextColor(Color.parseColor("#34D399")); // Chữ xanh lá
            holder.cardStatus.setCardBackgroundColor(Color.parseColor("#064E3B")); // Nền xanh thẫm
        }
        // Nếu chưa có phòng thì ẨN (Tàng hình rút gọn)
        else {
            holder.tvRoom.setVisibility(View.GONE);
            holder.cardStatus.setVisibility(View.GONE);
        }

        // 4. Sự kiện nút gọi điện thoại
        holder.btnCall.setOnClickListener(v -> {
            // Mốt ông muốn bấm nút này để gọi thẳng thì thêm Intent(Intent.ACTION_DIAL) ở đây
        });
    }

    @Override
    public int getItemCount() {
        // Check null để tránh app bị crash nếu chưa có dữ liệu
        if (listKhach != null) {
            return listKhach.size();
        }
        return 0;
    }

    // Class ViewHolder để ánh xạ các thành phần trong item_khach_thue.xml
    public static class KhachThueViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoom, tvName, tvPhone, tvStatus;
        MaterialCardView cardStatus;
        ImageView btnCall;

        public KhachThueViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoom = itemView.findViewById(R.id.tv_room_name);
            tvName = itemView.findViewById(R.id.tv_tenant_name);
            tvPhone = itemView.findViewById(R.id.tv_tenant_phone);
            tvStatus = itemView.findViewById(R.id.tv_status_text);
            cardStatus = itemView.findViewById(R.id.card_status_bg);
            btnCall = itemView.findViewById(R.id.btn_call_tenant);
        }
    }
}