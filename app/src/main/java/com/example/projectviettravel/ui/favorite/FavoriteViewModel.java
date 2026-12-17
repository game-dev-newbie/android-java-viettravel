package com.example.projectviettravel.ui.favorite;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.projectviettravel.data.model.FavoritePlace;
import com.example.projectviettravel.data.repository.FavoriteRepository;
import com.example.projectviettravel.utils.UiState;
import java.util.*;
public class FavoriteViewModel extends AndroidViewModel {
    private final FavoriteRepository repository;
    private final MutableLiveData<UiState<List<FavoritePlace>>> state = new MutableLiveData<>(UiState.idle());
    private boolean cleared;
    /**
     * Khởi tạo ViewModel với repository yêu thích dùng chung của ứng dụng.
     */
    public FavoriteViewModel(@NonNull Application app) {
        super(app);
        repository = FavoriteRepository.getInstance(app);
    }
    /**
     * Cung cấp LiveData chứa trạng thái tải và danh sách địa điểm yêu thích.
     */
    public LiveData<UiState<List<FavoritePlace>>> getState() { return state; }
    /**
     * Bắt đầu đọc danh sách yêu thích, giữ dữ liệu cũ và tránh gửi trùng khi đang tải.
     */
    public void load() {
        if (cleared || state.getValue().getStatus() == UiState.Status.LOADING) return;
        List<FavoritePlace> old = state.getValue().getData();
        state.setValue(UiState.loading(old));
        read(old);
    }
    /**
     * Đọc danh sách từ SQLite qua repository và cập nhật trạng thái thành công, rỗng hoặc lỗi.
     */
    private void read(List<FavoritePlace> old) {
        repository.getAll(new FavoriteRepository.FavoriteCallback<>() {
            /**
             * Cập nhật danh sách yêu thích và chọn trạng thái thành công hoặc rỗng tùy kết quả.
             */
            @Override
            public void onSuccess(List<FavoritePlace> rows) {
                if (!cleared)
                    state.setValue(rows.isEmpty() ? UiState.empty(rows) : UiState.success(rows));
            }

            /**
             * Thông báo lỗi đọc danh sách yêu thích và giữ nội dung trước đó.
             */
            @Override
            public void onError(String message) {
                if (!cleared) state.setValue(UiState.error(old, message));
            }
        });
    }
    /**
     * Xóa địa điểm theo mã rồi đọc lại danh sách; giữ dữ liệu cũ nếu thao tác thất bại.
     */
    public void remove(String id) {
        if (cleared || state.getValue().getStatus() == UiState.Status.LOADING) return;
        List<FavoritePlace> old = state.getValue().getData();
        state.setValue(UiState.loading(old));
        repository.delete(id, new FavoriteRepository.FavoriteCallback<>() {
            /**
             * Đọc lại danh sách yêu thích sau khi xóa địa điểm thành công.
             */
            @Override
            public void onSuccess(Boolean ignored) {
                if (!cleared) read(old);
            }

            /**
             * Thông báo lỗi xóa địa điểm và giữ danh sách yêu thích trước đó.
             */
            @Override
            public void onError(String message) {
                if (!cleared) state.setValue(UiState.error(old, message));
            }
        });
    }
    /**
     * Đánh dấu ViewModel đã kết thúc để các callback đến muộn không cập nhật LiveData.
     */
    @Override
    protected void onCleared() { cleared = true; }
}
