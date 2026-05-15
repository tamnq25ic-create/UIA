package com.uiadorms.model;

import com.google.gson.annotations.SerializedName;

public class Phong {

    @SerializedName("maPhong")
    private int maPhong;

    @SerializedName("giaThue")
    private double giaThue;

    // Thêm LoaiPhong cho khớp DB
    @SerializedName("loaiPhong")
    private String loaiPhong;

    @SerializedName("tenPhong")
    private String tenPhong;

    // Thêm TrangThai cho khớp DB
    @SerializedName("trangThai")
    private String trangThai;

    // ================= GETTER =================
    public int getMaPhong() { return maPhong; }
    public double getGiaThue() { return giaThue; }
    public String getLoaiPhong() { return loaiPhong; }
    public String getTenPhong() { return tenPhong; }
    public String getTrangThai() { return trangThai; }

    // ================= SETTER =================
    public void setMaPhong(int maPhong) { this.maPhong = maPhong; }
    public void setGiaThue(double giaThue) { this.giaThue = giaThue; }
    public void setLoaiPhong(String loaiPhong) { this.loaiPhong = loaiPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}