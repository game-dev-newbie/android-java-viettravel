package com.example.projectviettravel.data.repository;

import androidx.annotation.NonNull;
import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryRepository {
    public interface Listener {
        void onSuccess(List<Category> categories);
        void onError(String message);
    }

    private final TravelApiService service;

    public CategoryRepository(TravelApiService service) {
        this.service = service;
    }

    public Call<?> getCategories(Listener listener) {
        Call<ApiResponse<List<Category>>> request = service.getCategories();
        request.enqueue(new Callback<ApiResponse<List<Category>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Category>>> call,
                                   @NonNull Response<ApiResponse<List<Category>>> response) {
                if (call.isCanceled()) return;
                ApiResponse<List<Category>> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess() && body.getData() != null) {
                    listener.onSuccess(body.getData());
                } else {
                    listener.onError("Không thể tải danh mục. Vui lòng thử lại.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Category>>> call, @NonNull Throwable error) {
                if (!call.isCanceled()) listener.onError("Không thể tải danh mục. Hãy kiểm tra kết nối và thử lại.");
            }
        });
        return request;
    }
}
