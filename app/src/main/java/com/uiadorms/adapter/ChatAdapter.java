package com.uiadorms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.uiadorms.R;
import com.uiadorms.model.ChatMessage;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_MINE = 1;
    private static final int TYPE_OTHER = 2;

    private List<ChatMessage> messageList;

    public ChatAdapter(List<ChatMessage> messageList) {
        this.messageList = messageList;
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage message = messageList.get(position);

        // ==========================================
        // LOGIC DÀNH CHO APP ADMIN (CHỦ TRỌ)
        // ==========================================
        // Sếp (Admin) thì isAdmin = true -> trả về TYPE_MINE (Bên phải)
        // Khách sinh viên thì isAdmin = false -> trả về TYPE_OTHER (Bên trái)
        if (message.isAdmin()) {
            return TYPE_MINE;
        } else {
            return TYPE_OTHER;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_MINE) {
            // Bên phải (Admin gửi)
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_right, parent, false);
            return new MineViewHolder(view);
        } else {
            // Bên trái (Khách gửi)
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_left, parent, false);
            return new OtherViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage message = messageList.get(position);

        if (holder instanceof MineViewHolder) {
            MineViewHolder sentHolder = (MineViewHolder) holder;

            // Load nội dung chữ và thời gian
            sentHolder.tvMessage.setText(message.getText());
            if (message.getTime() != null) {
                sentHolder.tvTime.setText(message.getTime());
            }

            // Xử lý ẩn/hiện ảnh và bong bóng chữ bên phải
            if (message.getImageUrl() != null && !message.getImageUrl().isEmpty()) {
                sentHolder.cvImage.setVisibility(View.VISIBLE);

                if (message.getText() == null || message.getText().isEmpty()) {
                    sentHolder.layoutText.setVisibility(View.GONE); // Có ảnh mà ko có chữ -> ẩn bong bóng chữ
                } else {
                    sentHolder.layoutText.setVisibility(View.VISIBLE);
                }

                // Load ảnh bằng Glide
                Glide.with(sentHolder.itemView.getContext())
                        .load(message.getImageUrl())
                        .into(sentHolder.ivImage);
            } else {
                // Không có ảnh thì ẩn khung ảnh đi
                sentHolder.cvImage.setVisibility(View.GONE);
                sentHolder.layoutText.setVisibility(View.VISIBLE);
            }

        } else {
            OtherViewHolder receivedHolder = (OtherViewHolder) holder;

            // Load nội dung chữ và thời gian bên trái
            receivedHolder.tvMessage.setText(message.getText());
            if (message.getTime() != null) {
                receivedHolder.tvTime.setText(message.getTime());
            }

            // Ẩn/hiện bong bóng chữ bên trái
            if (message.getText() == null || message.getText().isEmpty()) {
                receivedHolder.layoutText.setVisibility(View.GONE);
            } else {
                receivedHolder.layoutText.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // ==========================================
    // CLASS BÊN PHẢI (Admin gửi)
    // ==========================================
    static class MineViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;
        CardView cvImage;
        ImageView ivImage;
        View layoutText;
        TextView tvTime;

        MineViewHolder(View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message_right);
            cvImage = itemView.findViewById(R.id.cv_image_right);
            ivImage = itemView.findViewById(R.id.iv_message_right);
            layoutText = itemView.findViewById(R.id.layout_text_right);
            tvTime = itemView.findViewById(R.id.tv_time_right);
        }
    }

    // ==========================================
    // CLASS BÊN TRÁI (Khách gửi)
    // ==========================================
    static class OtherViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;
        View layoutText;
        TextView tvTime;

        OtherViewHolder(View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message_left);
            layoutText = itemView.findViewById(R.id.layout_text_left);
            tvTime = itemView.findViewById(R.id.tv_time_left);
        }
    }
}