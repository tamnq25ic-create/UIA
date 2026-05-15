package com.uiadorms.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.uiadorms.R;
import com.uiadorms.model.Phong;
import java.text.DecimalFormat;
import java.util.List;

public class PhongAdapter extends RecyclerView.Adapter<PhongAdapter.PhongViewHolder> {
    private List<Phong> list;
    private OnItemClickListener listener; // 1. Thêm biến Listener

    // 2. Tạo interface để báo về Activity
    public interface OnItemClickListener {
        void onItemClick(Phong phong);
    }

    // 3. Hàm set Listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public PhongAdapter(List<Phong> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public PhongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_phong_pro, parent, false);
        return new PhongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhongViewHolder holder, int position) {
        Phong p = list.get(position);

        holder.tvTen.setText(p.getTenPhong());
        holder.tvLoai.setText(p.getLoaiPhong());

        DecimalFormat formatter = new DecimalFormat("###,###,###");
        holder.tvGia.setText(formatter.format(p.getGiaThue()));

        String status = p.getTrangThai();

        if (status != null && (status.toLowerCase().contains("tr") || status.toLowerCase().contains("trong"))) {
            holder.tvStatus.setText("TRỐNG");
            holder.tvStatus.setTextColor(Color.parseColor("#22C55E"));
            holder.cardStatus.setCardBackgroundColor(Color.parseColor("#1A22C55E"));
        } else {
            holder.tvStatus.setText("ĐÃ THUÊ");
            holder.tvStatus.setTextColor(Color.parseColor("#EF4444"));
            holder.cardStatus.setCardBackgroundColor(Color.parseColor("#1AEF4444"));
        }

        // ==========================================
        // 4. BẮT SỰ KIỆN CLICK VÀO CẢ CÁI ITEM PHÒNG
        // ==========================================
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(p); // Ném cục dữ liệu "Phong" này về cho Activity
            }
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    class PhongViewHolder extends RecyclerView.ViewHolder {
        TextView tvTen, tvGia, tvLoai, tvStatus;
        MaterialCardView cardStatus;

        public PhongViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTen = itemView.findViewById(R.id.tv_item_ten_phong);
            tvGia = itemView.findViewById(R.id.tv_item_gia_phong);
            tvLoai = itemView.findViewById(R.id.chip_item_loai_phong);
            tvStatus = itemView.findViewById(R.id.tv_item_trang_thai);
            cardStatus = itemView.findViewById(R.id.card_status);
        }
    }
}