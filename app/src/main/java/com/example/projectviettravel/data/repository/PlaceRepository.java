package com.example.projectviettravel.data.repository;

import androidx.annotation.NonNull;

import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.PaginatedResponse;
import com.example.projectviettravel.data.remote.dto.Pagination;
import com.google.gson.JsonParseException;
import com.google.gson.stream.MalformedJsonException;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlaceRepository {
    private final TravelApiService apiService;

    public PlaceRepository(TravelApiService apiService) {
        this.apiService = apiService;
    }

    public interface DetailCallback {
        void onSuccess(com.example.projectviettravel.data.model.PlaceDetail detail);
        void onError(String message);
    }
    public Call<?> getPlaceDetail(String id, DetailCallback callback) {
        Call<com.example.projectviettravel.data.remote.dto.ApiResponse<com.example.projectviettravel.data.model.PlaceDetail>> request = apiService.getPlaceDetail(id);
        request.enqueue(new Callback<com.example.projectviettravel.data.remote.dto.ApiResponse<com.example.projectviettravel.data.model.PlaceDetail>>() {
            @Override public void onResponse(@NonNull Call<com.example.projectviettravel.data.remote.dto.ApiResponse<com.example.projectviettravel.data.model.PlaceDetail>> call,
                    @NonNull Response<com.example.projectviettravel.data.remote.dto.ApiResponse<com.example.projectviettravel.data.model.PlaceDetail>> response) {
                if (call.isCanceled()) return;
                com.example.projectviettravel.data.remote.dto.ApiResponse<com.example.projectviettravel.data.model.PlaceDetail> body = response.body();
                if (response.code() == 404) callback.onError("Địa điểm này không còn tồn tại.");
                else if (!response.isSuccessful() || body == null || !body.isSuccess() || body.getData() == null
                        || body.getData().getId() == null || !id.equals(body.getData().getId()))
                    callback.onError("Không thể tải thông tin địa điểm. Vui lòng thử lại.");
                else callback.onSuccess(body.getData());
            }
            @Override public void onFailure(@NonNull Call<com.example.projectviettravel.data.remote.dto.ApiResponse<com.example.projectviettravel.data.model.PlaceDetail>> call, @NonNull Throwable error) {
                if (!call.isCanceled()) callback.onError("Không thể tải chi tiết. Hãy kiểm tra kết nối và thử lại.");
            }
        });
        return request;
    }
    public interface PlacesCallback {
        void onSuccess(List<Place> places, Pagination pagination);
        void onError(String message);
    }

    /**
     * Returns the request so the owning ViewModel can cancel obsolete work.
     * Cancellation is deliberately silent: it is not a user-facing failure.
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
                category, province, search, Boolean.TRUE.equals(featured) ? true : null,
                page, limit);

        request.enqueue(new Callback<PaginatedResponse<Place>>() {
            @Override
            public void onResponse(@NonNull Call<PaginatedResponse<Place>> call,
                                   @NonNull Response<PaginatedResponse<Place>> response) {
                if (call.isCanceled()) {
                    return;
                }
                if (!response.isSuccessful()) {
                    callback.onError(response.code() >= 500
                            ? "Máy chủ đang gặp sự cố (HTTP " + response.code() + "). Vui lòng thử lại."
                            : "Không thể tải địa điểm (HTTP " + response.code() + "). Vui lòng thử lại.");
                    return;
                }

                PaginatedResponse<Place> body = response.body();
                if (body == null) {
                    callback.onError("Máy chủ không trả về nội dung. Vui lòng thử lại.");
                } else if (!body.isSuccess()) {
                    String message = body.getMessage();
                    callback.onError(message == null || message.trim().isEmpty()
                            ? "Máy chủ chưa thể xử lý yêu cầu. Vui lòng thử lại."
                            : message.trim());
                } else if (body.getData() == null || body.getData().contains(null)) {
                    callback.onError("Dữ liệu địa điểm không hợp lệ. Vui lòng thử lại.");
                } else {
                    // An empty list is a successful response, never a network error.
                    callback.onSuccess(body.getData(), body.getPagination());
                }
            }

            @Override
            public void onFailure(@NonNull Call<PaginatedResponse<Place>> call,
                                  @NonNull Throwable error) {
                if (call.isCanceled()) {
                    return;
                }
                if (error instanceof SocketTimeoutException) {
                    callback.onError("Máy chủ phản hồi quá lâu. Vui lòng thử lại.");
                } else if (error instanceof JsonParseException
                        || error instanceof MalformedJsonException
                        || error instanceof EOFException) {
                    callback.onError("Không thể đọc dữ liệu từ máy chủ. Vui lòng thử lại.");
                } else if (error instanceof IOException) {
                    callback.onError("Không thể kết nối máy chủ. Hãy kiểm tra Internet và thử lại.");
                } else {
                    callback.onError("Không thể tải danh sách địa điểm. Vui lòng thử lại.");
                }
            }
        });
        return request;
    }
}
