package com.uiadorms.model;

import com.google.gson.annotations.SerializedName;

public class ChiTietHoaDon {

    // 🌟 BỔ SUNG BIẾN maHD ĐỂ KHÔNG BỊ LỖI setMaHD
    @SerializedName(value = "maHD", alternate = {"MaHD"})
    private Integer maHD;

    @SerializedName(value = "loaiKhoanThu", alternate = {"LoaiKhoanThu"})
    private String loaiKhoanThu;

    @SerializedName(value = "chiSoCu", alternate = {"ChiSoCu"})
    private Integer chiSoCu;

    @SerializedName(value = "chiSoMoi", alternate = {"ChiSoMoi"})
    private Integer chiSoMoi;

    @SerializedName(value = "soLuong", alternate = {"SoLuong"})
    private Double soLuong;

    @SerializedName(value = "donGia", alternate = {"DonGia"})
    private Double donGia;

    @SerializedName(value = "thanhTien", alternate = {"ThanhTien"})
    private Double thanhTien;

    // ================= GETTER =================
    public Integer getMaHD() { return maHD; }
    public String getLoaiKhoanThu() { return loaiKhoanThu; }
    public Integer getChiSoCu() { return chiSoCu; }
    public Integer getChiSoMoi() { return chiSoMoi; }
    public Double getSoLuong() { return soLuong; }
    public Double getDonGia() { return donGia; }
    public Double getThanhTien() { return thanhTien; }

    // ================= SETTER (BỔ SUNG ĐỂ HẾT LỖI ĐỎ) =================
    public void setMaHD(Integer maHD) {
        this.maHD = maHD;
    }

    public void setLoaiKhoanThu(String loaiKhoanThu) {
        this.loaiKhoanThu = loaiKhoanThu;
    }

    public void setChiSoCu(Integer chiSoCu) {
        this.chiSoCu = chiSoCu;
    }

    public void setChiSoMoi(Integer chiSoMoi) {
        this.chiSoMoi = chiSoMoi;
    }

    public void setSoLuong(Double soLuong) {
        this.soLuong = soLuong;
    }

    public void setDonGia(Double donGia) {
        this.donGia = donGia;
    }

    public void setThanhTien(Double thanhTien) {
        this.thanhTien = thanhTien;
    }
}