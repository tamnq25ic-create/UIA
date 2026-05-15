package com.uiadorms.adapter;

import android.content.Context;
// ĐÃ XÓA DÒNG IMPORT SAI CỦA ANDROID STUDIO!
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.uiadorms.R;
import com.uiadorms.model.ChatMessage; // Đây mới là Model xịn của ông nè!

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;

    private Context context;
    private List<ChatMessage> messageList; // Đã đổi thành ChatMessage

    public MessageAdapter(Context context, List<ChatMessage> messageList) { // Đã đổi thành ChatMessage
        this.context = context;
        this.messageList = messageList;
    }

    @Override
    public int getItemViewType(int position) {
        // Logic chuẩn: Admin gửi -> Tin nhắn nhận (Bên trái), Sinh viên gửi -> Tin nhắn gửi (Bên phải)
        return messageList.get(position).isAdmin() ? VIEW_TYPE_RECEIVED : VIEW_TYPE_SENT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_message_right, parent, false);
            return new SentMessageHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_message_left, parent, false);
            return new ReceivedMessageHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage message = messageList.get(position); // Đã đổi thành ChatMessage

        if (holder.getItemViewType() == VIEW_TYPE_SENT) {
            SentMessageHolder sentHolder = (SentMessageHolder) holder;
            sentHolder.tvMessage.setText(message.getText());
            sentHolder.tvTime.setText(message.getTime());

            // --- XỬ LÝ ẢNH BẰNG GLIDE ---
            if (message.getImageUrl() != null && !message.getImageUrl().isEmpty()) {
                sentHolder.cvImage.setVisibility(View.VISIBLE);

                // Nếu gửi ảnh mà không kèm chữ thì ẩn khung chữ đi
                if (message.getText() == null || message.getText().isEmpty()) {
                    sentHolder.layoutText.setVisibility(View.GONE);
                } else {
                    sentHolder.layoutText.setVisibility(View.VISIBLE);
                }

                // Load ảnh từ điện thoại vào ImageView
                Glide.with(context)
                        .load(message.getImageUrl())
                        .into(sentHolder.ivImage);
            } else {
                sentHolder.cvImage.setVisibility(View.GONE);
                sentHolder.layoutText.setVisibility(View.VISIBLE);
            }

        } else {
            ReceivedMessageHolder receivedHolder = (ReceivedMessageHolder) holder;
            receivedHolder.tvMessage.setText(message.getText());
            receivedHolder.tvTime.setText(message.getTime());
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    static class SentMessageHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime;
        LinearLayout layoutText;
        CardView cvImage;
        ImageView ivImage;

        SentMessageHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message_right);
            tvTime = itemView.findViewById(R.id.tv_time_right);
            layoutText = itemView.findViewById(R.id.layout_text_right);
            cvImage = itemView.findViewById(R.id.cv_image_right);
            ivImage = itemView.findViewById(R.id.iv_message_right);
        }
    }

    static class ReceivedMessageHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime;

        ReceivedMessageHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message_left);
            tvTime = itemView.findViewById(R.id.tv_time_left);
        }
    }
}