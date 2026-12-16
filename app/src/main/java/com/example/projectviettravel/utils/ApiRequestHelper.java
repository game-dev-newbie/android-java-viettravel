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
    private ApiRequestHelper() {}

    public interface SuccessCallback<T> {
        void onSuccess(T data);
    }

    public interface ErrorCallback {
        void onError(String message);
    }

    public static String getHttpErrorMessage(int code) {
        if (code >= 500) {
            return "Máy chủ đang gặp sự cố. Vui lòng thử lại.";
        }

        return "Không thể tải dữ liệu (HTTP " + code + "). Vui lòng thử lại.";
    }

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

    public static String getBusinessErrorMessage(String message) {
        return message == null || message.trim().isEmpty()
                ? "Máy chủ chưa thể xử lý yêu cầu."
                : message.trim();
    }
    public static <T> Call<T> enqueue(
            Call<T> request,
            String notFoundMessage,
            SuccessCallback<T> successCallback,
            ErrorCallback errorCallback) {

        request.enqueue(new Callback<T>() {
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

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable error) {
                if (call.isCanceled()) return;

                errorCallback.onError(getFailureMessage(error));
            }
        });

        return request;
    }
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
