package com.example.projectviettravel.utils;

import androidx.annotation.NonNull;

import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.google.gson.JsonParseException;
import com.google.gson.stream.MalformedJsonException;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketTimeoutException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class ApiRequestHelper {
    /**
     * Ngăn tạo đối tượng vì lớp chỉ cung cấp các hàm xử lý yêu cầu API dùng chung.
     */
    private ApiRequestHelper() {}

    public interface SuccessCallback<T> {
        /**
         * Nhận dữ liệu hợp lệ sau khi yêu cầu API được xử lý thành công.
         */
        void onSuccess(T data);
    }

    public interface ErrorCallback {
        /**
         * Nhận thông báo lỗi để bên gọi cập nhật trạng thái hoặc hiển thị cho người dùng.
         */
        void onError(String message);
    }

    /**
     * Chuyển mã lỗi HTTP thành thông báo dễ hiểu, phân biệt lỗi máy chủ từ mã 500 trở lên.
     */
    public static String getHttpErrorMessage(int code) {
        if (code >= 500) {
            return "Máy chủ đang gặp sự cố. Vui lòng thử lại.";
        }

        return "Không thể tải dữ liệu (HTTP " + code + "). Vui lòng thử lại.";
    }

    /**
     * Chuyển lỗi hết thời gian chờ, đọc JSON, kết nối hoặc lỗi khác thành thông báo tiếng Việt.
     */
    public static String getFailureMessage(Throwable error) {
        if (error instanceof SocketTimeoutException) {
            return "Máy chủ phản hồi quá lâu. Vui lòng thử lại.";
        }

        if (error instanceof JsonParseException
                || error instanceof MalformedJsonException
                || error instanceof EOFException) {
            return "Không thể đọc dữ liệu từ máy chủ.";
        }

        if (error instanceof IOException) {
            return "Không thể tải dữ liệu. Hãy kiểm tra kết nối.";
        }

        return "Đã xảy ra lỗi. Vui lòng thử lại.";
    }

    /**
     * Dùng thông báo nghiệp vụ từ máy chủ sau khi cắt khoảng trắng, hoặc dùng thông báo mặc định nếu rỗng.
     */
    public static String getBusinessErrorMessage(String message) {
        return message == null || message.trim().isEmpty()
                ? "Máy chủ chưa thể xử lý yêu cầu."
                : message.trim();
    }
    /**
     * Gửi yêu cầu Retrofit bất đồng bộ và xử lý chung lỗi HTTP, nội dung rỗng, lỗi kết nối; trả Call để bên gọi có thể hủy.
     */
    public static <T> Call<T> enqueue(
            Call<T> request,
            String notFoundMessage,
            SuccessCallback<T> successCallback,
            ErrorCallback errorCallback) {

        request.enqueue(new Callback<T>() {
            /**
             * Bỏ qua yêu cầu đã hủy, kiểm tra mã HTTP và nội dung phản hồi rồi chuyển dữ liệu hoặc lỗi cho callback.
             */
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {

                // Kiểm tra request bị hủy
                if (call.isCanceled()) return;

                // Kiểm tra lỗi 404 đặc thù
                if (response.code() == 404 && notFoundMessage != null) {
                    errorCallback.onError(notFoundMessage);
                    return;
                }

                // Kiểm tra HTTP Status
                if (!response.isSuccessful()) {
                    errorCallback.onError(getHttpErrorMessage(response.code()));
                    return;
                }

                T body = response.body();

                // Kiểm tra Response Body
                if (body == null) {
                    errorCallback.onError("Máy chủ không trả về nội dung.");
                    return;
                }

                successCallback.onSuccess(body);
            }

            /**
             * Bỏ qua yêu cầu đã hủy và chuyển lỗi thực thi thành thông báo dễ hiểu cho callback.
             */
            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable error) {
                if (call.isCanceled()) return;

                errorCallback.onError(getFailureMessage(error));
            }
        });

        return request;
    }
    /**
     * Gửi yêu cầu trả về ApiResponse, kiểm tra cờ thành công và dữ liệu khác null trước khi trả riêng phần data.
     */
    public static <T> Call<ApiResponse<T>> enqueueData(
            Call<ApiResponse<T>> request,
            String notFoundMessage,
            SuccessCallback<T> successCallback,
            ErrorCallback errorCallback) {

        return enqueue(request, notFoundMessage, body -> {
                    if (!body.isSuccess()) {
                        errorCallback.onError(getBusinessErrorMessage(body.getMessage()));
                        return;
                    }

                    T data = body.getData();

                    if (data == null) {
                        errorCallback.onError("Dữ liệu không hợp lệ.");
                        return;
                    }

                    successCallback.onSuccess(data);
                },
                errorCallback
        );
    }
}
