package com.example.projectviettravel.support;

import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.model.PlaceDetail;
import com.example.projectviettravel.data.remote.TravelApiService;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.data.remote.dto.PaginatedResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;
import okio.Timeout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Deterministic transport: tests decide when each response/failure arrives. */
public final class ControllablePlacesService implements TravelApiService {
    public final List<PendingCall> calls = new ArrayList<>();

    @Override
    public Call<PaginatedResponse<Place>> getPlaces(
            String category, String province, String search, Boolean featured,
            Integer page, Integer limit) {
        PendingCall call = new PendingCall(category, province, search, featured, page, limit);
        calls.add(call);
        return call;
    }

    @Override
    public Call<ApiResponse<List<Category>>> getCategories() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Call<ApiResponse<List<String>>> getProvinces() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Call<ApiResponse<PlaceDetail>> getPlaceDetail(String id) {
        throw new UnsupportedOperationException();
    }

    public static final class PendingCall implements Call<PaginatedResponse<Place>> {
        public final String category;
        public final String province;
        public final String search;
        public final Boolean featured;
        public final Integer page;
        public final Integer limit;
        private Callback<PaginatedResponse<Place>> callback;
        private boolean canceled;
        private boolean executed;

        public PendingCall(String category, String province, String search, Boolean featured,
                           Integer page, Integer limit) {
            this.category = category;
            this.province = province;
            this.search = search;
            this.featured = featured;
            this.page = page;
            this.limit = limit;
        }

        public void respond(Response<PaginatedResponse<Place>> response) {
            callback.onResponse(this, response);
        }

        public void fail(Throwable error) {
            callback.onFailure(this, error);
        }

        @Override
        public void enqueue(Callback<PaginatedResponse<Place>> callback) {
            if (executed) {
                throw new IllegalStateException("Request already executed");
            }
            executed = true;
            this.callback = callback;
        }

        @Override
        public Response<PaginatedResponse<Place>> execute() throws IOException {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isExecuted() {
            return executed;
        }

        @Override
        public void cancel() {
            canceled = true;
        }

        @Override
        public boolean isCanceled() {
            return canceled;
        }

        @Override
        public Call<PaginatedResponse<Place>> clone() {
            return new PendingCall(category, province, search, featured, page, limit);
        }

        @Override
        public Request request() {
            return new Request.Builder().url("https://example.test/api/v1/places").build();
        }

        @Override
        public Timeout timeout() {
            return new Timeout();
        }
    }
}
