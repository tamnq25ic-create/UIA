package com.uiadorms.model;

import com.google.gson.annotations.SerializedName;

public class ChatMessage {

    @SerializedName("MaTinNhan") // Vẫn bắt đúng tên cột từ API trả về
    private int id;

    @SerializedName("MaTK")
    private int maTK;

    @SerializedName("NoiDung")
    private String text;       // Đổi tên biến thành text để hàm getText() hoạt động

    @SerializedName("ImageUrl")
    private String imageUrl;   // Bổ sung link ảnh để hàm getImageUrl() hoạt động

    @SerializedName("ThoiGian")
    private String time;       // Đổi tên biến thành time để hàm getTime() hoạt động

    @SerializedName("IsAdmin")
    private boolean isAdmin;

    // ==========================================
    // BỔ SUNG 2 TRƯỜNG NÀY ĐỂ DÙNG CHUNG CHO MÀN HÌNH INBOX
    // ==========================================
    @SerializedName("TenKhach")
    private String tenKhach;

    @SerializedName("TenPhong")
    private String tenPhong;

    // Constructor (Giữ nguyên như cũ cho đỡ vỡ code các chỗ khác)
    public ChatMessage(int maTK, String text, String imageUrl, String time, boolean isAdmin) {
        this.maTK = maTK;
        this.text = text;
        this.imageUrl = imageUrl;
        this.time = time;
        this.isAdmin = isAdmin;
    }

    // ==========================================
    // Các hàm Getter CHUẨN để ChatAdapter không bị báo lỗi đỏ nữa
    // ==========================================
    public int getId() { return id; }

    public int getMaTK() { return maTK; }

    public String getText() { return text; }

    public String getImageUrl() { return imageUrl; }

    public String getTime() { return time; }

    public boolean isAdmin() { return isAdmin; }

    // ==========================================
    // GETTER CHO MÀN HÌNH INBOX
    // ==========================================
    public String getTenKhach() { return tenKhach; }

    public String getTenPhong() { return tenPhong; }
}