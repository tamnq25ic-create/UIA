package com.uiadorms.model;

import com.google.gson.annotations.SerializedName;

public class SuaChua {

    @SerializedName("maSC")
    private int maSC;

    @SerializedName("maTK")
    private int maTK; // THÊM CÁI NÀY VÀO SẾP ƠI

    @SerializedName("tieuDe")
    private String tieuDe;

    @SerializedName("noiDung")
    private String noiDung;

    @SerializedName("trangThai")
    private String trangThai;

    @SerializedName("ngayBao")
    private String ngayBao; // Thêm ngayBao để Admin biết khách báo lúc nào

    // Nếu sếp muốn lấy thông tin khách (phức tạp hơn) thì giữ lại cái này
    @SerializedName("khachThue")
    private KhachThue khachThue;

    // ==========================================
    // GETTER & SETTER (Sửa lại cho khớp tên biến)
    // ==========================================

    public int getMaSC() { return maSC; }
    public void setMaSC(int maSC) { this.maSC = maSC; }

    public int getMaTK() { return maTK; }
    public void setMaTK(int maTK) { this.maTK = maTK; }

    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getNgayBao() { return ngayBao; }
    public void setNgayBao(String ngayBao) { this.ngayBao = ngayBao; }

    public KhachThue getKhachThue() { return khachThue; }
    public void setKhachThue(KhachThue khachThue) { this.khachThue = khachThue; }
}