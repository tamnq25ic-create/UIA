package com.uiadorms.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.uiadorms.R;
import com.uiadorms.model.Invoice;
import java.util.List;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.ViewHolder> {

    public interface OnInvoiceClickListener {
        void onInvoiceClick(Invoice invoice);
    }

    private List<Invoice> list;
    private OnInvoiceClickListener listener;

    public InvoiceAdapter(List<Invoice> list, OnInvoiceClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invoice, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Invoice inv = list.get(position);

        holder.tvKy.setText("Kỳ: " + (inv.getKyThanhToan() != null ? inv.getKyThanhToan() : "Đang cập nhật"));
        holder.tvTongTien.setText(String.format(java.util.Locale.US, "%,.0fđ", inv.getTongTien()));

        String status = inv.getTrangThai() != null ? inv.getTrangThai() : "Chưa thanh toán";

        // XỬ LÝ GIAO DIỆN HUY HIỆU (BADGE) VIP PRO
        if (inv.isPaid()) {
            holder.tvTrangThai.setText("Đã hoàn tất");
            holder.tvTrangThai.setTextColor(Color.parseColor("#34C759")); // Chữ Xanh lá
            holder.tvTrangThai.setBackgroundResource(R.drawable.bg_status_paid); // Nền Xanh
        } else if (status.equalsIgnoreCase("Chờ xác nhận")) {
            holder.tvTrangThai.setText("Đang chờ duyệt");
            holder.tvTrangThai.setTextColor(Color.parseColor("#FF9500")); // Chữ Cam
            holder.tvTrangThai.setBackgroundResource(R.drawable.bg_status_waiting); // Nền Cam
        } else {
            holder.tvTrangThai.setText("Chưa đóng");
            holder.tvTrangThai.setTextColor(Color.parseColor("#FF3B30")); // Chữ Đỏ
            holder.tvTrangThai.setBackgroundResource(R.drawable.bg_status_unpaid); // Nền Đỏ
        }

        // BẮT SỰ KIỆN CLICK CHUYỂN TRANG
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onInvoiceClick(inv);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKy, tvTongTien, tvTrangThai;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKy = itemView.findViewById(R.id.tv_ky_thanh_toan);
            tvTongTien = itemView.findViewById(R.id.tv_tong_tien);
            tvTrangThai = itemView.findViewById(R.id.tv_trang_thai);
        }
    }
}