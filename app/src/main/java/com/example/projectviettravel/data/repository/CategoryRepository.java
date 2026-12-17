package com.example.projectviettravel.data.repository;

import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.utils.ApiRequestHelper;

import java.util.List;
import retrofit2.Call;

public class CategoryRepository {
    public interface CategoryCallback {
        /**
         * Nhận danh sách danh mục sau khi tải thành công.
         */
        void onSuccess(List<Category> categories);
        /**
         * Nhận thông báo lỗi để bên gọi cập nhật trạng thái hoặc hiển thị cho người dùng.
         */
        void onError(String message);
    }

    private final TravelApiService apiService;

    /**
     * Nhận dịch vụ API dùng để tải danh mục.
     */
    public CategoryRepository(TravelApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Tải danh mục bất đồng bộ, kiểm tra danh sách không chứa phần tử null rồi chuyển dữ liệu hoặc lỗi cho callback.
     */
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
