package com.uiadorms.model;

import com.google.gson.annotations.SerializedName;

public class KhachThue {

    @SerializedName("maKhach")
    private int maKhach;

    @SerializedName("tenKhach")
    private String tenKhach;

    @SerializedName("sdt")
    private String soDienThoai;

    @SerializedName("cccd")
    private String cccd;

    // 🚨 SỬA LỚN: Dùng luôn class Phong thật của hệ thống, bỏ cái PhongObj đi!
    @SerializedName("phong")
    private Phong phong;

    // ================= GETTER =================
    public int getMaKhach() { return maKhach; }
    public String getTenKhach() { return tenKhach; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getCccd() { return cccd; }

    // 🚨 THÊM HÀM NÀY: Để bên KhachThueAdapter có thể gọi khach.getPhong()
    public Phong getPhong() { return phong; }

    public int getMaPhong() {
        if (this.phong != null) {
            return this.phong.getMaPhong();
        }
        return 0;
    }

    // ================= SETTER =================
    public void setMaKhach(int maKhach) { this.maKhach = maKhach; }
    public void setTenKhach(String tenKhach) { this.tenKhach = tenKhach; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    // 🚨 SỬA LỚN: Truyền object Phong thật vào
    public void setPhong(Phong phong) { this.phong = phong; }

}