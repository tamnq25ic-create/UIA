package com.uiadorms.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Invoice {

    // Đã thêm alternate "id", "maHoaDon" đề phòng Backend đổi tên làm sai mã HĐ
    @SerializedName(value = "maHD", alternate = {"MaHD", "id", "maHoaDon"})
    private int maHD;

    // 🌟 ĐÂY LÀ CHỖ QUYẾT ĐỊNH: Phải dùng object Phong để hứng data lồng nhau!
    @SerializedName(value = "phong", alternate = {"Phong"})
    private Phong phong;

    @SerializedName(value = "kyThanhToan", alternate = {"KyThanhToan"})
    private String kyThanhToan;

    @SerializedName(value = "tongTien", alternate = {"TongTien"})
    private double tongTien;

    @SerializedName(value = "trangThai", alternate = {"TrangThai"})
    private String trangThai;

    @SerializedName(value = "chiTietHoaDon", alternate = {"ChiTietHoaDon", "danhSachChiTiet"})
    private List<ChiTietHoaDon> chiTietHoaDon;

    // Getters
    public int getMaHD() { return maHD; }

    // 🌟 Hàm này lấy mã phòng từ bên trong object Phong ra
    public int getMaPhong() {
        if (phong != null) {
            return phong.getMaPhong(); // Nhớ check class Phong.java có hàm này chưa nha sếp
        }
        return 0;
    }

    // Thêm hàm này cho chắc ăn
    public Phong getPhong() { return phong; }

    public String getKyThanhToan() { return kyThanhToan; }
    public double getTongTien() { return tongTien; }
    public String getTrangThai() { return trangThai; }
    public List<ChiTietHoaDon> getChiTietHoaDon() { return chiTietHoaDon; }

    public boolean isPaid() {
        return trangThai != null && (trangThai.equalsIgnoreCase("Đã thanh toán") || trangThai.equalsIgnoreCase("Da thanh toan"));
    }
}