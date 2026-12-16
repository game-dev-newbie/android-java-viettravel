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

    public PlaceRepository(TravelApiService apiService) {
        this.apiService = apiService;
    }

    public interface PlaceDetailCallback {
        void onSuccess(PlaceDetail detail);
        void onError(String message);
    }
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
        void onSuccess(List<Place> places, Pagination pagination);
        void onError(String message);
    }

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
