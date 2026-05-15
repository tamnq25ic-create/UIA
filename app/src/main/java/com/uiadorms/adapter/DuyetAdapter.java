package com.uiadorms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.uiadorms.R;
import com.uiadorms.model.Invoice;

import java.util.List;
import java.util.Locale;

public class DuyetAdapter extends RecyclerView.Adapter<DuyetAdapter.DuyetViewHolder> {

    private List<Invoice> items;
    private OnDuyetClickListener listener;

    // 🌟 ĐÃ THÊM: onXemChiTiet để báo cho Activity biết là Boss muốn xem chi tiết
    public interface OnDuyetClickListener {
        void onXacNhan(Invoice inv);
        void onNhacNho(Invoice inv);
        void onXemChiTiet(Invoice inv);
    }

    public DuyetAdapter(List<Invoice> items, OnDuyetClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DuyetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_duyet_hoa_don, parent, false);
        return new DuyetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DuyetViewHolder holder, int position) {
        Invoice inv = items.get(position);

        // Gắn thông tin cơ bản
        holder.tvPhong.setText("Mã HĐ: " + inv.getMaHD() + " (Phòng " + inv.getMaPhong() + ")");
        holder.tvTongTien.setText(String.format(Locale.US, "%,.0fđ", inv.getTongTien()));

        // Chống null crash
        String status = inv.getTrangThai();
        if (status == null) status = "";

        // BIẾN HÓA GIAO DIỆN THEO TRẠNG THÁI CHUẨN THỰC TẾ
        if (status.equalsIgnoreCase("Chờ xác nhận")) {
            // --- TAB 1: KHÁCH ĐÃ NỘP QUA APP ---
            holder.tvTrangThai.setText("Khách đã nộp - Đang chờ duyệt");
            holder.tvTrangThai.setTextColor(android.graphics.Color.parseColor("#38BDF8")); // Xanh dương

            // Ẩn nút Nhắc nhở đi, chỉ để lại nút Duyệt
            holder.btnNhacNho.setVisibility(View.GONE);

            // Cấu hình nút Xanh lá
            holder.btnXacNhan.setVisibility(View.VISIBLE);
            holder.btnXacNhan.setText("XÁC NHẬN");
            holder.btnXacNhan.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#00E676"))); // Xanh lá
            holder.btnXacNhan.setTextColor(android.graphics.Color.parseColor("#09090B")); // Chữ đen
            holder.btnXacNhan.setIconResource(android.R.drawable.ic_menu_save);

            // Bắn sự kiện Xác nhận
            holder.btnXacNhan.setOnClickListener(v -> listener.onXacNhan(inv));

        } else if (status.equalsIgnoreCase("Chưa thanh toán")) {
            // --- TAB 2: CHƯA NỘP (HIỆN CẢ 2 NÚT) ---
            holder.tvTrangThai.setText("Chưa đóng tiền");
            holder.tvTrangThai.setTextColor(android.graphics.Color.parseColor("#F43F5E")); // Đỏ

            // Hiện và cấu hình nút Nhắc nhở (Viền Vàng)
            holder.btnNhacNho.setVisibility(View.VISIBLE);
            holder.btnNhacNho.setOnClickListener(v -> listener.onNhacNho(inv));

            // Hiện và cấu hình nút Thu Trực Tiếp (Xanh Dương)
            holder.btnXacNhan.setVisibility(View.VISIBLE);
            holder.btnXacNhan.setText("THU TRỰC TIẾP");
            holder.btnXacNhan.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#3B82F6"))); // Xanh dương
            holder.btnXacNhan.setTextColor(android.graphics.Color.parseColor("#FFFFFF")); // Chữ trắng
            holder.btnXacNhan.setIconResource(android.R.drawable.ic_menu_agenda);

            // Bắn sự kiện Xác nhận (Thu tiền trực tiếp)
            holder.btnXacNhan.setOnClickListener(v -> listener.onXacNhan(inv));
        }

        // 🌟 ĐÃ THÊM: Bắn sự kiện khi Boss chọt vào khoảng trống trên cái thẻ
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onXemChiTiet(inv);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class DuyetViewHolder extends RecyclerView.ViewHolder {
        TextView tvPhong, tvTongTien, tvTrangThai;
        MaterialButton btnXacNhan, btnNhacNho;

        public DuyetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPhong = itemView.findViewById(R.id.tv_phong_hoa_don);
            tvTongTien = itemView.findViewById(R.id.tv_tong_tien_duyet);
            tvTrangThai = itemView.findViewById(R.id.tv_trang_thai_duyet);
            btnXacNhan = itemView.findViewById(R.id.btn_xac_nhan_thu);
            btnNhacNho = itemView.findViewById(R.id.btn_nhac_nho);
        }
    }
}