package com.example.projectviettravel.data.mapper;
import com.example.projectviettravel.data.model.*;
public final class FavoriteMapper {
    private FavoriteMapper() { }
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
