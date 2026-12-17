package com.example.projectviettravel.data.remote.dto;

import java.util.List;

public class PaginatedResponse<T> {
    private boolean success;
    private String message;
    private List<T> data;
    private Pagination pagination;

    /**
     * Trả về cờ cho biết yêu cầu API có thành công hay không.
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Gán cờ cho biết yêu cầu API có thành công hay không.
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Trả về thông báo do API trả về.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Gán thông báo do API trả về.
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Trả về dữ liệu do API trả về.
     */
    public List<T> getData() {
        return data;
    }

    /**
     * Gán dữ liệu do API trả về.
     */
    public void setData(List<T> data) {
        this.data = data;
    }

    /**
     * Trả về thông tin phân trang đi kèm kết quả.
     */
    public Pagination getPagination() {
        return pagination;
    }

    /**
     * Gán thông tin phân trang đi kèm kết quả.
     */
    public void setPagination(Pagination pagination) {
        this.pagination = pagination;
    }
}
