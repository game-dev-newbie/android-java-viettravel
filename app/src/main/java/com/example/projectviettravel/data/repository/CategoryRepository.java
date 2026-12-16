package com.example.projectviettravel.data.repository;

import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.utils.ApiRequestHelper;

import java.util.List;
import retrofit2.Call;

public class CategoryRepository {
    public interface CategoryCallback {
        void onSuccess(List<Category> categories);
        void onError(String message);
    }

    private final TravelApiService apiService;

    public CategoryRepository(TravelApiService apiService) {
        this.apiService = apiService;
    }

    public Call<ApiResponse<List<Category>>> getCategories(CategoryCallback callback) {
        Call<ApiResponse<List<Category>>> request = apiService.getCategories();

        return ApiRequestHelper.enqueueData(
                request,
                null,
                categories -> {
                    if (categories.contains(null)) {
                        callback.onError("Dữ liệu danh mục không hợp lệ");
                        return;
                    }
                    callback.onSuccess(categories);
                },
                message -> callback.onError(message)
        );
    }
}
