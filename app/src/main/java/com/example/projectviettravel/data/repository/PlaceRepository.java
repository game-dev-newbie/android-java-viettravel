package com.example.projectviettravel.data.repository;

import androidx.annotation.NonNull;

import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.PaginatedResponse;
import com.example.projectviettravel.data.remote.dto.Pagination;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlaceRepository {
    private final TravelApiService apiService;

    public PlaceRepository(TravelApiService apiService) {
        this.apiService = apiService;
    }
    public interface PlacesCallback {
        void onSuccess(List<Place> places, Pagination pagination);
        void onError(String message);
    }

    public void getPlaces(
            String category,
            String province,
            String search,
            Boolean featured,
            int page,
            int limit,
            PlacesCallback callback) {
        Call<PaginatedResponse<Place>> call = apiService.getPlaces(
                category,
                province,
                search,
                featured,
                page,
                limit);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<PaginatedResponse<Place>> call, @NonNull Response<PaginatedResponse<Place>> response) {
                PaginatedResponse<Place> resBody = response.body();
                if (response.isSuccessful()
                        && resBody != null
                        && resBody.isSuccess()
                        && resBody.getData() != null) {
                    callback.onSuccess(resBody.getData(), resBody.getPagination());
                } else {
                    callback.onError("Không thể tải danh sách địa điểm");
                }
            }

            @Override
            public void onFailure(@NonNull Call<PaginatedResponse<Place>> call, @NonNull Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Lỗi kết nối mạng!");
            }
        });

    }
}
