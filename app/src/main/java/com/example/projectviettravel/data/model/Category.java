package com.example.projectviettravel.data.model;

public class Category {

    private String id;
    private String name;
    private String description;
    private String imageUrl;

    /**
     * Tạo đối tượng danh mục để gán dữ liệu sau.
     */
    public Category() {}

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
     * Trả về nội dung mô tả.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gán nội dung mô tả.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Trả về đường dẫn ảnh minh họa.
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Gán đường dẫn ảnh minh họa.
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
