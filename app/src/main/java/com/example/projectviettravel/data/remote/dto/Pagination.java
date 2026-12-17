package com.example.projectviettravel.data.remote.dto;

public class Pagination {
    private int page;
    private int limit;
    private int totalItems;
    private int totalPages;
    private boolean hasNextPage;

    /**
     * Trả về cờ cho biết còn trang tiếp theo hay không.
     */
    public boolean isHasNextPage() {
        return hasNextPage;
    }

    /**
     * Gán cờ cho biết còn trang tiếp theo hay không.
     */
    public void setHasNextPage(boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
    }

    /**
     * Trả về tổng số trang kết quả.
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Gán tổng số trang kết quả.
     */
    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    /**
     * Trả về tổng số phần tử khớp truy vấn.
     */
    public int getTotalItems() {
        return totalItems;
    }

    /**
     * Gán tổng số phần tử khớp truy vấn.
     */
    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    /**
     * Trả về số phần tử tối đa trên mỗi trang.
     */
    public int getLimit() {
        return limit;
    }

    /**
     * Gán số phần tử tối đa trên mỗi trang.
     */
    public void setLimit(int limit) {
        this.limit = limit;
    }

    /**
     * Trả về số trang hiện tại.
     */
    public int getPage() {
        return page;
    }

    /**
     * Gán số trang hiện tại.
     */
    public void setPage(int page) {
        this.page = page;
    }
}
