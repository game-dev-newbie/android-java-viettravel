package com.example.projectviettravel.data.repository;

import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.utils.ApiRequestHelper;

import java.util.*;
import retrofit2.*;

public class ProvinceRepository {
    public interface ProvinceCallback {
        void onSuccess(List<String> provinces);
        void onError(String message);
    }
    private final TravelApiService apiService;
    public ProvinceRepository(TravelApiService apiService) { this.apiService = apiService; }
    public Call<ApiResponse<List<String>>> getProvinces(ProvinceCallback callback) {
        Call<ApiResponse<List<String>>> request = apiService.getProvinces();

        return ApiRequestHelper.enqueueData(
                request,
                null,
                provinces -> {
                    Set<String> unique = new LinkedHashSet<>();

                    for (String province : provinces) {
                        if (province != null && !province.trim().isEmpty()) {
                            unique.add(province.trim());
                        }
                    }
                    callback.onSuccess(new ArrayList<>(unique));

                },
                message -> callback.onError(message)
        );
    }
}
