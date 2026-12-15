package com.example.projectviettravel.data.repository;

import androidx.annotation.NonNull;
import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import java.util.*;
import retrofit2.*;

public class ProvinceRepository {
    public interface Listener {
        void onSuccess(List<String> provinces);
        void onError(String message);
    }
    private final TravelApiService service;
    public ProvinceRepository(TravelApiService service) { this.service = service; }
    public Call<?> getProvinces(Listener listener) {
        Call<ApiResponse<List<String>>> request = service.getProvinces();
        request.enqueue(new Callback<ApiResponse<List<String>>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<List<String>>> call,
                                            @NonNull Response<ApiResponse<List<String>>> response) {
                if (call.isCanceled()) return;
                ApiResponse<List<String>> body = response.body();
                if (!response.isSuccessful() || body == null || !body.isSuccess() || body.getData() == null) {
                    listener.onError("Không thể tải tỉnh/thành. Vui lòng thử lại.");
                    return;
                }
                Set<String> unique = new LinkedHashSet<>();
                for (String province : body.getData()) {
                    if (province != null && !province.trim().isEmpty()) unique.add(province);
                }
                listener.onSuccess(new ArrayList<>(unique));
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<String>>> call, @NonNull Throwable error) {
                if (!call.isCanceled()) listener.onError("Không thể tải tỉnh/thành. Hãy kiểm tra kết nối và thử lại.");
            }
        });
        return request;
    }
}
