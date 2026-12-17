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

    /**
     * Khai báo yêu cầu GET lấy danh mục; Call trả về chỉ thực thi khi được enqueue hoặc execute.
     */
    @GET("categories")
    Call<ApiResponse<List<Category>>> getCategories();

    /**
     * Khai báo yêu cầu GET lấy tỉnh/thành phố; Call trả về chưa tự thực thi.
     */
    @GET("provinces")
    Call<ApiResponse<List<String>>> getProvinces();

    /**
     * Khai báo yêu cầu GET tìm địa điểm theo bộ lọc và phân trang; tham số null được bỏ khỏi URL truy vấn.
     */
    @GET("places")
    Call<PaginatedResponse<Place>> getPlaces(
            @Query("category") String category,
            @Query("province") String province,
            @Query("search") String search,
            @Query("featured") Boolean featured,
            @Query("page") Integer page,
            @Query("limit") Integer limit
    );

    /**
     * Khai báo yêu cầu GET lấy chi tiết địa điểm, dùng id làm tham số đường dẫn.
     */
    @GET("places/{id}")
    Call<ApiResponse<PlaceDetail>> getPlaceDetail(
            @Path("id") String id
    );
}

