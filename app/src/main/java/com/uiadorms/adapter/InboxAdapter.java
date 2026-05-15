package com.uiadorms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.uiadorms.R;
import com.uiadorms.model.ChatMessage; // Dùng ChatMessage cho đồng bộ sếp ơi
import java.util.List;

public class InboxAdapter extends RecyclerView.Adapter<InboxAdapter.InboxViewHolder> {

    private List<ChatMessage> listUsers;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ChatMessage user);
    }

    public InboxAdapter(List<ChatMessage> listUsers, OnItemClickListener listener) {
        this.listUsers = listUsers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InboxViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inbox, parent, false);
        return new InboxViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InboxViewHolder holder, int position) {
        ChatMessage user = listUsers.get(position);

        if (user != null) {
            // 1. Lấy Tên Khách (khớp với user.put("TenKhach",...) ở Servlet)
            String tenKhach = (user.getTenKhach() != null && !user.getTenKhach().isEmpty())
                    ? user.getTenKhach() : "Khách thuê";

            // 2. Lấy Tên Phòng (khớp với user.put("TenPhong",...) ở Servlet)
            String phong = (user.getTenPhong() != null && !user.getTenPhong().isEmpty())
                    ? user.getTenPhong() : "Chưa có phòng";

            // 3. Hiển thị lên TextView
            holder.tvTenKhach.setText(tenKhach + " - " + phong);

            // 4. Hiển thị Mã TK (Khớp với MaTK ở Servlet)
            holder.tvMaTK.setText("Mã tài khoản: " + user.getMaTK());

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(user);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return listUsers != null ? listUsers.size() : 0;
    }

    static class InboxViewHolder extends RecyclerView.ViewHolder {
        TextView tvTenKhach, tvMaTK;

        public InboxViewHolder(@NonNull View itemView) {
            super(itemView);
            // Sếp kiểm tra kỹ ID txtTenKhach trong item_inbox.xml nhé
            tvTenKhach = itemView.findViewById(R.id.txtTenKhach);
            tvMaTK = itemView.findViewById(R.id.tvMaTK);
        }
    }
}