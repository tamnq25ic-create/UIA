package com.uiadorms.api;

import com.uiadorms.model.ChatMessage;
import com.uiadorms.model.ChiTietHoaDon;
import com.uiadorms.model.DienNuocRequest;
import com.uiadorms.model.HopDong;
import com.uiadorms.model.Invoice;
import com.uiadorms.model.KhachThue;
import com.uiadorms.model.Phong;
import com.uiadorms.model.SuaChua;
import com.uiadorms.model.TaiKhoan;
import com.uiadorms.model.ThongKeResponse;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {

    // ===============================================================
    // ĐĂNG NHẬP
    // ===============================================================

    @Headers("Accept: application/json")
    @FormUrlEncoded
    @POST("login")
    Call<TaiKhoan> login(
            @Field("username") String sdt,
            @Field("password") String matKhau
    );

    // ===============================================================
    // HỢP ĐỒNG
    // ===============================================================

    @Headers("Accept: application/json")
    @GET("api/hopdong")
    Call<List<HopDong>> getHopDongByMaKhach(
            @Query("maTK") int maTK
    );

    @Headers("Accept: application/json")
    @GET("api/hopdong")
    Call<List<HopDong>> getAllHopDong();

    @Headers("Content-Type: application/json")
    @POST("api/hopdong/add")
    Call<Void> addHopDong(@Body HopDong hopDong);

    @FormUrlEncoded
    @POST("api/hopdong/delete")
    Call<ResponseBody> deleteHopDong(
            @Field("maHopDong") int maHopDong
    );

    // ===============================================================
    // HÓA ĐƠN
    // ===============================================================

    @Headers("Accept: application/json")
    @GET("api/hoadon/tongtien-chuadong")
    Call<Double> getTongTienChuaDong(
            @Query("maPhong") int maPhong
    );

    @Headers("Accept: application/json")
    @GET("api/diennuoc")
    Call<List<Invoice>> getDienNuocByMaPhong(
            @Query("maPhong") int maPhong
    );

    @Headers("Accept: application/json")
    @GET("api/hoadon/all")
    Call<List<Invoice>> getAllHoaDon();

    @Headers("Accept: application/json")
    @GET("api/hoadon/chitiet")
    Call<List<ChiTietHoaDon>> getChiTietHoaDon(
            @Query("maHD") int maHD
    );

    @FormUrlEncoded
    @POST("api/hoadon/thanhtoan")
    Call<Void> thanhToanHoaDon(
            @Field("maPhong") int maPhong
    );

    @FormUrlEncoded
    @POST("api/hoadon/xacnhan")
    Call<ResponseBody> xacNhanThanhToan(
            @Field("maHD") int maHD
    );

    @Headers("Content-Type: application/json")
    @POST("chitiethoadon/them")
    Call<ResponseBody> themChiTietPhuPhi(
            @Body ChiTietHoaDon chiTiet
    );

    // ===============================================================
    // KHÁCH THUÊ
    // ===============================================================

    @Headers("Accept: application/json")
    @GET("api/khachthue/profile")
    Call<KhachThue> getProfile(
            @Query("maTK") int maTK
    );

    @Headers("Accept: application/json")
    @GET("api/khachthue/all")
    Call<List<KhachThue>> getDanhSachKhach();

    @Headers("Content-Type: application/json")
    @POST("api/khachthue/add")
    Call<Void> addKhachThue(
            @Body KhachThue khachThue
    );

    @FormUrlEncoded
    @POST("api/khachthue/delete")
    Call<ResponseBody> deleteKhachThue(
            @Field("maKhach") int maKhach
    );

    // ===============================================================
    // PHÒNG
    // ===============================================================

    @Headers("Accept: application/json")
    @GET("api/phong/all")
    Call<List<Phong>> getAllPhong();

    @Headers("Content-Type: application/json")
    @POST("api/phong/add")
    Call<Void> addPhong(
            @Body Phong phong
    );

    // ===============================================================
    // SỬA CHỮA / BÁO SỰ CỐ
    // ===============================================================

    @FormUrlEncoded
    @POST("api/sua-chua")
    Call<ResponseBody> guiBaoSuCo(
            @Field("maTK") int maTK,
            @Field("tieuDe") String tieuDe,
            @Field("moTa") String moTa
    );

    // Dùng chung một hàm này cho cả User và Admin
    @Headers("Accept: application/json")
    @GET("api/sua-chua")
    Call<List<SuaChua>> getDanhSachSuCo(@Query("maTK") Integer maTK);

    // ===============================================================
    // CHAT
    // ===============================================================

    @Headers("Accept: application/json")
    @GET("api/chat")
    Call<List<ChatMessage>> getMessages(
            @Query("maTK") int maTK
    );

    @FormUrlEncoded
    @POST("api/chat")
    Call<ResponseBody> sendMessage(
            @Field("maTK") int maTK,
            @Field("noiDung") String noiDung,
            @Field("isAdmin") boolean isAdmin
    );

    @Multipart
    @POST("api/chat/upload_image")
    Call<ResponseBody> sendImageMessage(
            @Part("maTK") RequestBody maTK,
            @Part MultipartBody.Part image
    );

    @Headers("Accept: application/json")
    @GET("api/chat/list")
    Call<List<ChatMessage>> getListChatUsers();

    // ===============================================================
    // TIỆN ÍCH / THỐNG KÊ / CÀI ĐẶT
    // ===============================================================

    @Headers("Content-Type: application/json")
    @POST("api/dien-nuoc/luu")
    Call<Void> luuChiSoDienNuoc(@Body DienNuocRequest request);

    @Headers("Accept: application/json")
    @GET("api/admin/thong-ke")
    Call<ThongKeResponse> getThongKeAdmin();

    @FormUrlEncoded
    @POST("api/admin/setting")
    Call<ResponseBody> doiMatKhau(
            @Field("action") String action,
            @Field("maTK") int maTK,
            @Field("matKhauCu") String matKhauCu,
            @Field("matKhauMoi") String matKhauMoi
    );

    @FormUrlEncoded
    @POST("api/admin/setting")
    Call<ResponseBody> capNhatDonGia(
            @Field("action") String action,
            @Field("giaDien") double giaDien,
            @Field("giaNuoc") double giaNuoc
    );
}