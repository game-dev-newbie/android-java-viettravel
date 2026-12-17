package com.example.projectviettravel.data.repository;

import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.utils.ApiRequestHelper;

import java.util.*;
import retrofit2.*;

public class ProvinceRepository {
    public interface ProvinceCallback {
        /**
         * Nhận danh sách tỉnh/thành phố đã được làm sạch và loại trùng.
         */
        void onSuccess(List<String> provinces);
        /**
         * Nhận thông báo lỗi để bên gọi cập nhật trạng thái hoặc hiển thị cho người dùng.
         */
        void onError(String message);
    }
    private final TravelApiService apiService;
    /**
     * Nhận dịch vụ API dùng để tải tỉnh/thành phố.
     */
    public ProvinceRepository(TravelApiService apiService) { this.apiService = apiService; }
    /**
     * Tải tỉnh/thành phố bất đồng bộ, bỏ tên rỗng, cắt khoảng trắng hai đầu và loại tên trùng trước khi trả kết quả.
     */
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
