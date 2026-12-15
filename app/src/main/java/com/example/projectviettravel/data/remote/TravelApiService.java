package com.example.projectviettravel.data.remote;


import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.model.PlaceDetail;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.data.remote.dto.PaginatedResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TravelApiService {

    @GET("categories")
    Call<ApiResponse<List<Category>>> getCategories();

    @GET("provinces")
    Call<ApiResponse<List<String>>> getProvinces();

    @GET("places")
    Call<PaginatedResponse<Place>> getPlaces(
            @Query("category") String category,
            @Query("province") String province,
            @Query("search") String search,
            @Query("featured") Boolean featured,
            @Query("page") Integer page,
            @Query("limit") Integer limit
    );

    @GET("places/{id}")
    Call<ApiResponse<PlaceDetail>> getPlaceDetail(
            @Path("id") String id
    );
}

