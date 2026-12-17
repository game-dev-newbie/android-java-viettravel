package com.example.projectviettravel.data.model;

public class PlaceImage {
    private String url;
    private String thumbnailUrl;

    private String caption;
    private String author;

    private String sourceUrl;
    private String license;

    /**
     * Tạo đối tượng chứa thông tin ảnh để gán dữ liệu sau.
     */
    public PlaceImage() {}

    /**
     * Trả về đường dẫn ảnh gốc.
     */
    public String getUrl() {
        return url;
    }

    /**
     * Gán đường dẫn ảnh gốc.
     */
    public void setUrl(String url) {
        this.url = url;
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
     * Trả về chú thích của ảnh.
     */
    public String getCaption() {
        return caption;
    }

    /**
     * Gán chú thích của ảnh.
     */
    public void setCaption(String caption) {
        this.caption = caption;
    }

    /**
     * Trả về tên tác giả ảnh.
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Gán tên tác giả ảnh.
     */
    public void setAuthor(String author) {
        this.author = author;
    }

    /**
     * Trả về đường dẫn nguồn tham khảo.
     */
    public String getSourceUrl() {
        return sourceUrl;
    }

    /**
     * Gán đường dẫn nguồn tham khảo.
     */
    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    /**
     * Trả về thông tin giấy phép sử dụng ảnh.
     */
    public String getLicense() {
        return license;
    }

    /**
     * Gán thông tin giấy phép sử dụng ảnh.
     */
    public void setLicense(String license) {
        this.license = license;
    }
}
