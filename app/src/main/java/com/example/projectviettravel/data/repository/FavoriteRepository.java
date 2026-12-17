package com.example.projectviettravel.data.repository;
import android.content.Context;
import android.os.*;
import com.example.projectviettravel.data.local.*;
import com.example.projectviettravel.data.model.*;
import java.util.*;
import java.util.concurrent.*;

public final class FavoriteRepository {
    public interface FavoriteCallback<T> {
        /**
         * Nhận kết quả thao tác SQLite trên luồng chính.
         */
        void onSuccess(T value);
        /**
         * Nhận thông báo lỗi để bên gọi cập nhật trạng thái hoặc hiển thị cho người dùng.
         */
        void onError(String message);
    }
    private static FavoriteRepository instance;
    /**
     * Lấy repository yêu thích dùng chung, khởi tạo bằng Application Context để tránh giữ tham chiếu Activity.
     */
    public static synchronized FavoriteRepository getInstance(Context context) {
        if (instance == null)
            instance = new FavoriteRepository(
                    new FavoriteDAO(
                            new DatabaseHelper(context.getApplicationContext()
                            )
                    )
            );
        return instance;
    }
    private final FavoriteDAO dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    /**
     * Nhận DAO để thực hiện các thao tác lưu trữ địa điểm yêu thích.
     */
    private FavoriteRepository(FavoriteDAO dao) { this.dao = dao; }
    /**
     * Chạy thao tác SQLite tuần tự trên luồng nền và chuyển callback thành công hoặc lỗi về luồng chính.
     */
    private <T> void execute(Callable<T> work, FavoriteCallback<T> favoriteCallback) {
        executor.execute(() -> {
            try {
                T value = work.call();
                main.post(() -> favoriteCallback.onSuccess(value));
            }
            catch (Exception error) {
                main.post(() -> favoriteCallback.onError("Không thể đọc hoặc lưu danh sách yêu thích. Vui lòng thử lại."));
            }
        });
    }
    /**
     * Kiểm tra địa điểm đã được yêu thích trên luồng nền, rồi trả kết quả boolean về luồng chính.
     */
    public void exists(String id, FavoriteCallback<Boolean> favoriteCallback) {
        execute(() -> dao.exists(id), favoriteCallback);
    }
    /**
     * Lưu địa điểm yêu thích trên luồng nền; callback nhận true khi thao tác hoàn tất.
     */
    public void insert(FavoritePlace place, FavoriteCallback<Boolean> favoriteCallback) {
        execute(() -> {
            dao.insert(place);
            return true;
            }, favoriteCallback);
    }
    /**
     * Xóa địa điểm yêu thích trên luồng nền; callback nhận false biểu thị địa điểm không còn được yêu thích.
     */
    public void delete(String id, FavoriteCallback<Boolean> favoriteCallback) {
        execute(() -> {
            dao.delete(id);
            return false;
            }, favoriteCallback);
    }
    /**
     * Đọc danh sách yêu thích trên luồng nền và chuyển kết quả về luồng chính.
     */
    public void getAll(FavoriteCallback<List<FavoritePlace>> favoriteCallback) {
        execute(dao::getAll, favoriteCallback);
    }
}
