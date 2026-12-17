package com.example.projectviettravel.data.repository;

import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.model.PlaceDetail;
import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.data.remote.dto.PaginatedResponse;
import com.example.projectviettravel.data.remote.dto.Pagination;
import com.example.projectviettravel.utils.ApiRequestHelper;

import java.util.List;

import retrofit2.Call;

public class PlaceRepository {
    private final TravelApiService apiService;

    /**
     * Nhận dịch vụ API dùng để tải danh sách và chi tiết địa điểm.
     */
    public PlaceRepository(TravelApiService apiService) {
        this.apiService = apiService;
    }

    public interface PlaceDetailCallback {
        /**
         * Nhận thông tin chi tiết địa điểm sau khi kiểm tra dữ liệu hợp lệ.
         */
        void onSuccess(PlaceDetail detail);
        /**
         * Nhận thông báo lỗi để bên gọi cập nhật trạng thái hoặc hiển thị cho người dùng.
         */
        void onError(String message);
    }
    /**
     * Tải chi tiết bất đồng bộ, kiểm tra mã trả về khớp mã đã yêu cầu và chuyển dữ liệu hoặc lỗi cho callback.
     */
    public Call<ApiResponse<PlaceDetail>> getPlaceDetail(String id, PlaceDetailCallback callback) {
        // Gửi request
        Call<ApiResponse<PlaceDetail>> request = apiService.getPlaceDetail(id);

        return ApiRequestHelper.enqueueData(
                request,
                "Địa điểm không tồn tại",
                detail -> {
                    if (id == null || !id.equals(detail.getId())) {
                        callback.onError("Dữ liệu địa điểm không hợp lệ");
                        return;
                    }
                    callback.onSuccess(detail);
                },
                message -> callback.onError(message)
        );
    }
    public interface PlacesCallback {
        /**
         * Nhận danh sách địa điểm và thông tin phân trang của kết quả.
         */
        void onSuccess(List<Place> places, Pagination pagination);
        /**
         * Nhận thông báo lỗi để bên gọi cập nhật trạng thái hoặc hiển thị cho người dùng.
         */
        void onError(String message);
    }

    /**
     * Tải địa điểm theo bộ lọc và phân trang, kiểm tra danh sách cùng thông tin phân trang trước khi chuyển kết quả cho callback.
     */
    public Call<PaginatedResponse<Place>> getPlaces(
            String category,
            String province,
            String search,
            Boolean featured,
            int page,
            int limit,
            PlacesCallback callback) {

        Call<PaginatedResponse<Place>> request = apiService.getPlaces(
                category,
                province,
                search,
                Boolean.TRUE.equals(featured) ? true : null,
                page,
                limit);

        return ApiRequestHelper.enqueue(
                request,
                null,
                body -> {
                    if (!body.isSuccess()) {
                        callback.onError(ApiRequestHelper.getBusinessErrorMessage(body.getMessage()));
                        return;
                    }

                    List<Place> places = body.getData();
                    Pagination pagination = body.getPagination();

                    if (places == null || places.contains(null) || pagination == null) {
                        callback.onError("Dữ liệu địa điểm không hợp lệ.");
                        return;
                    }

                    callback.onSuccess(places, pagination);
                },
                message -> callback.onError(message)
        );
    }
}
