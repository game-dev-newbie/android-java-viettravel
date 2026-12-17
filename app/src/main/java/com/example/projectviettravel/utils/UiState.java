package com.example.projectviettravel.utils;

/**
 * Trạng thái bất biến của dữ liệu được tải bất đồng bộ. Khi đang tải hoặc gặp lỗi,
 * có thể giữ dữ liệu cũ để giao diện quyết định cách hiển thị.
 */
public final class UiState<T> {
    public enum Status { IDLE, LOADING, SUCCESS, EMPTY, ERROR }

    private final Status status;
    private final T data;
    private final String message;

    /**
     * Tạo một trạng thái giao diện gồm trạng thái xử lý, dữ liệu và thông báo.
     */
    private UiState(Status status, T data, String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    /**
     * Tạo trạng thái ban đầu khi chưa thực hiện tải dữ liệu.
     */
    public static <T> UiState<T> idle() {
        return new UiState<>(Status.IDLE, null, null);
    }

    /**
     * Tạo trạng thái đang tải, có thể giữ dữ liệu trước đó để giao diện tiếp tục hiển thị.
     */
    public static <T> UiState<T> loading(T previousData) {
        return new UiState<>(Status.LOADING, previousData, null);
    }

    /**
     * Tạo trạng thái thành công kèm dữ liệu nhận được.
     */
    public static <T> UiState<T> success(T data) {
        return new UiState<>(Status.SUCCESS, data, null);
    }

    /**
     * Tạo trạng thái không có kết quả kèm dữ liệu được truyền vào.
     */
    public static <T> UiState<T> empty(T data) {
        return new UiState<>(Status.EMPTY, data, null);
    }

    /**
     * Tạo trạng thái lỗi kèm thông báo và dữ liệu cũ để giao diện có thể giữ nội dung đã tải.
     */
    public static <T> UiState<T> error(T previousData, String message) {
        return new UiState<>(Status.ERROR, previousData, message);
    }

    /**
     * Trả về trạng thái xử lý hiện tại của giao diện.
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Trả về dữ liệu đi kèm trạng thái; có thể là null khi chưa có dữ liệu.
     */
    public T getData() {
        return data;
    }

    /**
     * Trả về thông báo của trạng thái, thường dùng khi có lỗi.
     */
    public String getMessage() {
        return message;
    }
}
