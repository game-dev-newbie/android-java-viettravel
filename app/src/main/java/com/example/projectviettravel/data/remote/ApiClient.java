package com.example.projectviettravel.data.remote;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private static final String BASE_URL = "https://viettravel-api.onrender.com/api/v1/";
    private static volatile Retrofit retrofit;

    /**
     * Tạo đối tượng ApiClient; cấu hình Retrofit dùng chung được khởi tạo khi gọi getRetrofit.
     */
    public ApiClient() {
    }
    /**
     * Tạo một Retrofit dùng chung theo cơ chế khởi tạo trễ có đồng bộ, cấu hình URL API và bộ chuyển đổi JSON Gson.
     */
    public static Retrofit getRetrofit(){
        if (retrofit == null) {
            synchronized (ApiClient.class) {
                if (retrofit == null) {
                    retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofit;
    }
    /**
     * Tạo đối tượng triển khai TravelApiService từ cấu hình Retrofit dùng chung.
     */
    public static TravelApiService getService(){
        return getRetrofit().create(TravelApiService.class);
    }
}
