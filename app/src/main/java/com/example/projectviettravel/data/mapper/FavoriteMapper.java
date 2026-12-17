package com.example.projectviettravel.data.mapper;
import com.example.projectviettravel.data.model.*;
public final class FavoriteMapper {
    /**
     * Ngăn tạo đối tượng vì lớp chỉ cung cấp hàm chuyển đổi dùng chung.
     */
    private FavoriteMapper() { }
    /**
     * Sao chép thông tin cần lưu từ địa điểm sang FavoritePlace và ghi thời gian lưu hiện tại theo mili giây.
     */
    public static FavoritePlace fromPlace(Place place) {
        FavoritePlace favorite = new FavoritePlace();

        favorite.setPlaceId(place.getId());
        favorite.setName(place.getName());
        favorite.setProvince(place.getProvince());
        favorite.setThumbnailUrl(place.getThumbnailUrl());
        favorite.setShortDescription(place.getShortDescription());
        favorite.setLatitude(place.getLatitude());
        favorite.setLongitude(place.getLongitude());
        favorite.setSavedAt(System.currentTimeMillis());

        return favorite;
    }
}
