package com.uiadorms.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.uiadorms.R;
import com.uiadorms.model.SuaChua;

import java.util.List;

public class SuCoAdapter extends RecyclerView.Adapter<SuCoAdapter.SuCoViewHolder> {

    private List<SuaChua> listSuCo;
    private OnSuCoClickListener listener;

    public interface OnSuCoClickListener {
        void onHoanThanhClick(SuaChua suCo, int position);
    }

    public SuCoAdapter(List<SuaChua> listSuCo, OnSuCoClickListener listener) {
        this.listSuCo = listSuCo;
        this.listener = listener;
    }

    // Hàm cập nhật dữ liệu khi Admin load lại trang
    public void setList(List<SuaChua> list) {
        this.listSuCo = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SuCoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_su_co_admin, parent, false);
        return new SuCoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SuCoViewHolder holder, int position) {
        SuaChua suCo = listSuCo.get(position);

        // --- SỬA LẠI GETTER CHO KHỚP VỚI ENTITY ---
        holder.tvTieuDe.setText(suCo.getTieuDe() != null ? suCo.getTieuDe() : "Không tiêu đề");
        holder.tvNoiDung.setText(suCo.getNoiDung());
        holder.tvTrangThai.setText(suCo.getTrangThai());

        // Đổi màu trạng thái cho dễ phân biệt (Tùy chọn)
        if ("Chờ xử lý".equalsIgnoreCase(suCo.getTrangThai())) {
            holder.tvTrangThai.setTextColor(Color.parseColor("#FF3B30")); // Đỏ
            holder.btnHoanThanh.setVisibility(View.VISIBLE); // Còn chờ thì mới hiện nút sửa
        } else {
            holder.tvTrangThai.setTextColor(Color.parseColor("#34C759")); // Xanh
            holder.btnHoanThanh.setVisibility(View.GONE); // Xong rồi thì ẩn nút
        }

        // Bắt sự kiện bấm nút
        holder.btnHoanThanh.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHoanThanhClick(suCo, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listSuCo != null ? listSuCo.size() : 0;
    }

    public static class SuCoViewHolder extends RecyclerView.ViewHolder {
        TextView tvTieuDe, tvNoiDung, tvTrangThai, tvNgayBao;
        MaterialButton btnHoanThanh;

        public SuCoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTieuDe = itemView.findViewById(R.id.tv_tieu_de);
            tvNoiDung = itemView.findViewById(R.id.tv_noi_dung);
            tvTrangThai = itemView.findViewById(R.id.tv_trang_thai);
            tvNgayBao = itemView.findViewById(R.id.tv_ngay_bao);
            btnHoanThanh = itemView.findViewById(R.id.btn_hoan_thanh);
        }
    }
}