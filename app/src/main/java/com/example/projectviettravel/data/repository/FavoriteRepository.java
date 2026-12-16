package com.example.projectviettravel.data.repository;
import android.content.Context;
import android.os.*;
import com.example.projectviettravel.data.local.*;
import com.example.projectviettravel.data.model.*;
import java.util.*;
import java.util.concurrent.*;

public final class FavoriteRepository {
    public interface FavoriteCallback<T> {
        void onSuccess(T value);
        void onError(String message);
    }
    private static FavoriteRepository instance;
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
    private FavoriteRepository(FavoriteDAO dao) { this.dao = dao; }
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
    public void exists(String id, FavoriteCallback<Boolean> favoriteCallback) {
        execute(() -> dao.exists(id), favoriteCallback);
    }
    public void insert(FavoritePlace place, FavoriteCallback<Boolean> favoriteCallback) {
        execute(() -> {
            dao.insert(place);
            return true;
            }, favoriteCallback);
    }
    public void delete(String id, FavoriteCallback<Boolean> favoriteCallback) {
        execute(() -> {
            dao.delete(id);
            return false;
            }, favoriteCallback);
    }
    public void getAll(FavoriteCallback<List<FavoritePlace>> favoriteCallback) {
        execute(dao::getAll, favoriteCallback);
    }
}
