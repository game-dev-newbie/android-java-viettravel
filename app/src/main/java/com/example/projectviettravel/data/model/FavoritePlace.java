package com.example.projectviettravel.data.model;


public class FavoritePlace {
    private String placeId;
    private String name;
    private String province;

    private String thumbnailUrl;
    private String shortDescription;

    private Double latitude;
    private Double longitude;

    private long savedAt;

    /**
     * Tạo đối tượng lưu thông tin địa điểm yêu thích.
     */
    public FavoritePlace() {}

    /**
     * Trả về mã địa điểm.
     */
    public String getPlaceId() {
        return placeId;
    }

    /**
     * Gán mã địa điểm.
     */
    public void setPlaceId(String placeId) {
        this.placeId = placeId;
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
     * Trả về thời điểm lưu yêu thích tính bằng mili giây từ mốc Unix.
     */
    public long getSavedAt() {
        return savedAt;
    }

    /**
     * Gán thời điểm lưu yêu thích tính bằng mili giây từ mốc Unix.
     */
    public void setSavedAt(long savedAt) {
        this.savedAt = savedAt;
    }
}

