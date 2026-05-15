package com.uiadorms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.uiadorms.R;
import com.uiadorms.model.HopDong;
import java.text.DecimalFormat;
import java.util.List;

public class HopDongAdapter extends RecyclerView.Adapter<HopDongAdapter.HopDongViewHolder> {

    private List<HopDong> list;

    public HopDongAdapter(List<HopDong> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public HopDongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hop_dong, parent, false);
        return new HopDongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HopDongViewHolder holder, int position) {
        HopDong hd = list.get(position);

        // Lấy tên khách (tránh lỗi null nếu Backend lỗi)
        String tenKhach = (hd.getKhachThue() != null) ? hd.getKhachThue().getTenKhach() : "Khách ẩn danh";
        holder.tvTenKhach.setText(tenKhach);

        // Lấy tên phòng
        String tenPhong = (hd.getPhong() != null) ? hd.getPhong().getTenPhong() : "Chưa xếp phòng";
        holder.tvTenPhong.setText("Phòng: " + tenPhong);

        holder.tvNgayKy.setText("Ngày bắt đầu: " + hd.getNgayKy());
        holder.tvTrangThai.setText(hd.getTrangThai());

        // Format tiền cọc
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        holder.tvTienCoc.setText("Tiền cọc: " + formatter.format(hd.getTienCoc()) + " VNĐ");
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    class HopDongViewHolder extends RecyclerView.ViewHolder {
        TextView tvTenKhach, tvTenPhong, tvNgayKy, tvTienCoc, tvTrangThai;

        public HopDongViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTenKhach = itemView.findViewById(R.id.tv_item_ten_khach);
            tvTenPhong = itemView.findViewById(R.id.tv_item_ten_phong);
            tvNgayKy = itemView.findViewById(R.id.tv_item_ngay_ky);
            tvTienCoc = itemView.findViewById(R.id.tv_item_tien_coc);
            tvTrangThai = itemView.findViewById(R.id.tv_item_trang_thai);
        }
    }
}