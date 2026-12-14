package com.example.projectviettravel.data.remote;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private static final String BASE_URL = "https://viettravel-api.onrender.com/api/v1/";
    private static volatile Retrofit retrofit;

    public ApiClient() {
    }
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
    public static TravelApiService getService(){
        return getRetrofit().create(TravelApiService.class);
    }
}