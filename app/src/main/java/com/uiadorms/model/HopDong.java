package com.uiadorms.model;

public class HopDong {
    private int maHopDong;
    private String ngayKy;
    private String ngayVaoO;    // THÊM DÒNG NÀY
    private String ngayHetHan;
    private double tienCoc;
    private String trangThai;

    private KhachThue khachThue;
    private Phong phong;

    public HopDong() {
    }

    // --- Getter & Setter cho ngayVaoO (QUAN TRỌNG) ---
    public String getNgayVaoO() {
        return ngayVaoO;
    }

    public void setNgayVaoO(String ngayVaoO) {
        this.ngayVaoO = ngayVaoO;
    }

    // --- Các Getter & Setter cũ giữ nguyên ---
    public int getMaHopDong() { return maHopDong; }
    public void setMaHopDong(int maHopDong) { this.maHopDong = maHopDong; }
    public String getNgayKy() { return ngayKy; }
    public void setNgayKy(String ngayKy) { this.ngayKy = ngayKy; }
    public String getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(String ngayHetHan) { this.ngayHetHan = ngayHetHan; }
    public double getTienCoc() { return tienCoc; }
    public void setTienCoc(double tienCoc) { this.tienCoc = tienCoc; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public KhachThue getKhachThue() { return khachThue; }
    public void setKhachThue(KhachThue khachThue) { this.khachThue = khachThue; }
    public Phong getPhong() { return phong; }
    public void setPhong(Phong phong) { this.phong = phong; }
}