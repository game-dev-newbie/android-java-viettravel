package com.example.projectviettravel.data.model;


import java.util.ArrayList;
import java.util.List;

public class Place {

    private String id;
    private String name;

    private String shortDescription;
    private String thumbnailUrl;

    private String address;
    private String province;

    private Double latitude;
    private Double longitude;

    private List<String> categoryIds;

    private boolean featured;

    /**
     * Tạo địa điểm mới với danh sách mã danh mục ban đầu rỗng.
     */
    public Place() {
        categoryIds = new ArrayList<>();
    }

    /**
     * Trả về mã định danh.
     */
    public String getId() {
        return id;
    }

    /**
     * Gán mã định danh.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Trả về tên hiển thị.
     */
    public String getName() {
        return name;
    }

    /**
     * Gán tên hiển thị.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Trả về mô tả ngắn của địa điểm.
     */
    public String getShortDescription() {
        return shortDescription;
    }

    /**
     * Gán mô tả ngắn của địa điểm.
     */
    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    /**
     * Trả về đường dẫn ảnh thu nhỏ.
     */
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    /**
     * Gán đường dẫn ảnh thu nhỏ.
     */
    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    /**
     * Trả về địa chỉ địa điểm.
     */
    public String getAddress() {
        return address;
    }

    /**
     * Gán địa chỉ địa điểm.
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Trả về tỉnh/thành phố của địa điểm.
     */
    public String getProvince() {
        return province;
    }

    /**
     * Gán tỉnh/thành phố của địa điểm.
     */
    public void setProvince(String province) {
        this.province = province;
    }

    /**
     * Trả về vĩ độ của địa điểm.
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Gán vĩ độ của địa điểm.
     */
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    /**
     * Trả về kinh độ của địa điểm.
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Gán kinh độ của địa điểm.
     */
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    /**
     * Trả về danh sách mã danh mục của địa điểm.
     */
    public List<String> getCategoryIds() {
        return categoryIds;
    }

    /**
     * Gán danh sách mã danh mục của địa điểm.
     */
    public void setCategoryIds(List<String> categoryIds) {
        this.categoryIds = categoryIds;
    }

    /**
     * Trả về cờ đánh dấu địa điểm nổi bật.
     */
    public boolean isFeatured() {
        return featured;
    }

    /**
     * Gán cờ đánh dấu địa điểm nổi bật.
     */
    public void setFeatured(boolean featured) {
        this.featured = featured;
    }
}

