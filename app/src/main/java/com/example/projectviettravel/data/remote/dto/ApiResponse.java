package com.example.projectviettravel.data.remote.dto;

public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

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
    public T getData() {
        return data;
    }

    /**
     * Gán dữ liệu do API trả về.
     */
    public void setData(T data) {
        this.data = data;
    }
}
