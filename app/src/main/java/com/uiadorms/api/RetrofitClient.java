package com.uiadorms.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // THAY IP NÀY: Mở cmd gõ ipconfig lấy dòng IPv4 Address của máy ông
    // Nhớ giữ lại phần "http://" và ":8080/Tên_Project_Eclipse_Của_Ông/"
    private static final String BASE_URL = "http://192.168.137.1:8888/TroUIA/";

    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}