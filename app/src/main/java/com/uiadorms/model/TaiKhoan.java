package com.uiadorms.model;

import com.google.gson.annotations.SerializedName;

public class TaiKhoan {

    @SerializedName("maTK")
    private int maTK;

    @SerializedName("sdt")
    private String sdt;

    @SerializedName("matKhau")
    private String matKhau;

    @SerializedName("hoTen")
    private String hoTen;

    @SerializedName("vaiTro")
    private String vaiTro;

    // --- THÊM BIẾN MỚI ĐỂ LẤY MÃ PHÒNG TỪ API ---
    @SerializedName("maPhong")
    private int maPhong;

    public TaiKhoan() {}

    public int getMaTK() { return maTK; }
    public void setMaTK(int maTK) { this.maTK = maTK; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }

    public String getHoTen() {
        return hoTen != null ? hoTen : "Người dùng";
    }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getVaiTro() {
        if (vaiTro == null || vaiTro.trim().isEmpty()) {
            return "USER";
        }
        return vaiTro.trim().toUpperCase();
    }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    // --- THÊM GETTER & SETTER CHO maPhong ---
    public int getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(int maPhong) {
        this.maPhong = maPhong;
    }
}