package com.uiadorms.model;

import com.google.gson.annotations.SerializedName;

public class ThongKeResponse {

    @SerializedName("tongDoanhThu")
    private double tongDoanhThu;

    @SerializedName("phongTrong")
    private int phongTrong;

    @SerializedName("khachThue")
    private int khachThue;

    @SerializedName("hoaDonNo")
    private int hoaDonNo;

    @SerializedName("suCo")
    private int suCo;

    // --- Cần có Constructor trống cho Gson ---
    public ThongKeResponse() {
    }

    // --- Getters ---
    public double getTongDoanhThu() { return tongDoanhThu; }
    public int getPhongTrong() { return phongTrong; }
    public int getKhachThue() { return khachThue; }
    public int getHoaDonNo() { return hoaDonNo; }
    public int getSuCo() { return suCo; }

    // --- Setters (Nên có để tránh lỗi một số thư viện ép kiểu) ---
    public void setTongDoanhThu(double tongDoanhThu) { this.tongDoanhThu = tongDoanhThu; }
    public void setPhongTrong(int phongTrong) { this.phongTrong = phongTrong; }
    public void setKhachThue(int khachThue) { this.khachThue = khachThue; }
    public void setHoaDonNo(int hoaDonNo) { this.hoaDonNo = hoaDonNo; }
    public void setSuCo(int suCo) { this.suCo = suCo; }
}