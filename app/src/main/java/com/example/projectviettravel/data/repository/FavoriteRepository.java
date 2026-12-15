package com.example.projectviettravel.data.repository;
import android.content.Context;
import android.os.*;
import com.example.projectviettravel.data.local.*;
import com.example.projectviettravel.data.model.*;
import java.util.*;
import java.util.concurrent.*;

public final class FavoriteRepository {
    public interface Callback<T> { void onSuccess(T value); void onError(String message); }
    private static FavoriteRepository instance;
    public static synchronized FavoriteRepository getInstance(Context context) {
        if (instance == null) instance = new FavoriteRepository(new FavoriteDAO(new DatabaseHelper(context)));
        return instance;
    }
    private final FavoriteDAO dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private FavoriteRepository(FavoriteDAO dao) { this.dao = dao; }
    private <T> void execute(Callable<T> work, Callback<T> callback) {
        executor.execute(() -> {
            try { T value = work.call(); main.post(() -> callback.onSuccess(value)); }
            catch (Exception error) { main.post(() -> callback.onError("Không thể đọc hoặc lưu danh sách yêu thích. Vui lòng thử lại.")); }
        });
    }
    public void exists(String id, Callback<Boolean> callback) { execute(() -> dao.exists(id), callback); }
    public void insert(FavoritePlace place, Callback<Boolean> callback) {
        execute(() -> { dao.insert(place); return true; }, callback);
    }
    public void delete(String id, Callback<Boolean> callback) {
        execute(() -> { dao.delete(id); return false; }, callback);
    }
    public void getAll(Callback<List<FavoritePlace>> callback) { execute(dao::getAll, callback); }
}
