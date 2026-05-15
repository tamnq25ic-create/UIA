package com.uiadorms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.uiadorms.R;
import com.uiadorms.model.ChiTietHoaDon;
import java.util.List;

public class ChiTietAdapter extends RecyclerView.Adapter<ChiTietAdapter.ChiTietViewHolder> {

    private List<ChiTietHoaDon> list;

    public ChiTietAdapter(List<ChiTietHoaDon> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ChiTietViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chi_tiet_hoa_don, parent, false);
        return new ChiTietViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChiTietViewHolder holder, int position) {
        ChiTietHoaDon ct = list.get(position);

        // ĐÃ FIX LỖI TÊN CỘT Ở ĐÂY
        holder.tvTenKhoanThu.setText(ct.getLoaiKhoanThu());
        holder.tvThanhTien.setText(String.format("%,.0fđ", ct.getThanhTien()));

        if (ct.getChiSoMoi() != null && ct.getChiSoMoi() > 0) {
            holder.tvChiSo.setVisibility(View.VISIBLE);
            int soCu = (ct.getChiSoCu() != null) ? ct.getChiSoCu() : 0;
            int soMoi = ct.getChiSoMoi();
            int tieuThu = soMoi - soCu;
            holder.tvChiSo.setText("Chỉ số: " + soCu + " ➔ " + soMoi + " (" + tieuThu + ")");
        } else {
            holder.tvChiSo.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    public static class ChiTietViewHolder extends RecyclerView.ViewHolder {
        TextView tvTenKhoanThu, tvChiSo, tvThanhTien;

        public ChiTietViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTenKhoanThu = itemView.findViewById(R.id.tv_ten_khoan_thu);
            tvChiSo = itemView.findViewById(R.id.tv_chi_so);
            tvThanhTien = itemView.findViewById(R.id.tv_thanh_tien_ct);
        }
    }
}