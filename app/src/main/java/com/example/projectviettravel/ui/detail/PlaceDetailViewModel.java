package com.example.projectviettravel.ui.detail;

import androidx.annotation.NonNull;
import androidx.lifecycle.*;

import com.example.projectviettravel.data.mapper.FavoriteMapper;
import com.example.projectviettravel.data.model.PlaceDetail;
import com.example.projectviettravel.data.repository.FavoriteRepository;
import com.example.projectviettravel.data.repository.PlaceRepository;
import com.example.projectviettravel.utils.UiState;
import retrofit2.Call;

public class PlaceDetailViewModel extends ViewModel {
    private final PlaceRepository placeRepository;
    private final MutableLiveData<UiState<PlaceDetail>> placeDetailState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<UiState<Boolean>> favoriteState = new MutableLiveData<>(UiState.idle());
    private Call<?> request;
    private String placeId;
    private boolean cleared;
    private FavoriteRepository favoriteRepository;
    /**
     * Cung cấp LiveData chứa trạng thái đọc/ghi và giá trị đánh dấu yêu thích.
     */
    public LiveData<UiState<Boolean>> getFavoriteState() { return favoriteState; }
    /**
     * Gán repository thao tác với danh sách yêu thích trong SQLite.
     */
    public void setFavoriteRepository(FavoriteRepository repository) { favoriteRepository = repository; }
    /**
     * Nhận repository dùng để tải thông tin chi tiết địa điểm.
     */
    public PlaceDetailViewModel(PlaceRepository placeRepository) { this.placeRepository = placeRepository; }
    /**
     * Cung cấp LiveData chứa trạng thái tải và nội dung chi tiết địa điểm.
     */
    public LiveData<UiState<PlaceDetail>> getPlaceDetailState() { return placeDetailState; }
    /**
     * Tạo callback cập nhật trạng thái yêu thích, giữ giá trị trước đó nếu thao tác thất bại.
     */
    private FavoriteRepository.FavoriteCallback<Boolean> favoriteCallback(Boolean previous) {
        return new FavoriteRepository.FavoriteCallback<>() {
            /**
             * Cập nhật giá trị yêu thích nhận được từ thao tác SQLite nếu ViewModel còn hoạt động.
             */
            @Override
            public void onSuccess(Boolean value) {
                if (!cleared) favoriteState.setValue(UiState.success(value));
            }

            /**
             * Thông báo lỗi thao tác yêu thích và giữ giá trị trước đó.
             */
            @Override
            public void onError(String message) {
                if (!cleared) favoriteState.setValue(UiState.error(previous, message));
            }
        };
    }
    /**
     * Kiểm tra địa điểm hiện tại có trong SQLite hay không để đồng bộ nút yêu thích.
     */
    public void refreshFavorite() {
        if (cleared
                || favoriteRepository == null
                || placeId == null
                || placeId.trim().isEmpty()
                || favoriteState.getValue().getStatus() == UiState.Status.LOADING) return;
        Boolean old = favoriteState.getValue().getData();
        favoriteState.setValue(UiState.loading(old));
        favoriteRepository.exists(placeId, favoriteCallback(old));
    }
    /**
     * Thêm hoặc xóa địa điểm khỏi danh sách yêu thích; đọc lại trạng thái trước nếu chưa xác định được giá trị hiện tại.
     */
    public void toggleFavorite() {
        if (cleared
                || favoriteRepository == null
                || placeDetailState.getValue().getData() == null
                || favoriteState.getValue().getStatus() == UiState.Status.LOADING) return;
        if (favoriteState.getValue().getStatus() != UiState.Status.SUCCESS) {
            refreshFavorite();
            return;
        }
        Boolean old = favoriteState.getValue().getData();
        favoriteState.setValue(UiState.loading(old));
        if (Boolean.TRUE.equals(old)) favoriteRepository.delete(placeId, favoriteCallback(old));
        else favoriteRepository.insert(FavoriteMapper.fromPlace(placeDetailState.getValue().getData()), favoriteCallback(old));
    }

    /**
     * Ghi nhận mã địa điểm và tải lần đầu thông tin chi tiết cùng trạng thái yêu thích.
     */
    public void load(String id) {
        if (placeDetailState.getValue().getStatus() != UiState.Status.IDLE) return;
        placeId = id;
        refreshFavorite();
        fetch();
    }
    /**
     * Tải lại thông tin chi tiết khi lần tải trước đang báo lỗi.
     */
    public void retry() { if (placeDetailState.getValue().getStatus() == UiState.Status.ERROR) fetch(); }
    /**
     * Kiểm tra mã địa điểm, gọi repository và cập nhật trạng thái tải, thành công hoặc lỗi.
     */
    private void fetch() {
        if (cleared) return;
        if (placeId == null || placeId.trim().isEmpty()) {
            placeDetailState.setValue(UiState.error(null, "Mã địa điểm không hợp lệ.")); return;
        }
        placeDetailState.setValue(UiState.loading(null));
        request = placeRepository.getPlaceDetail(placeId, new PlaceRepository.PlaceDetailCallback() {
            /**
             * Đưa thông tin chi tiết vừa tải lên LiveData nếu ViewModel còn hoạt động.
             */
            @Override
            public void onSuccess(PlaceDetail detail) {
                if (!cleared) placeDetailState.setValue(UiState.success(detail));
            }

            /**
             * Cập nhật lỗi tải chi tiết để giao diện hiển thị thông báo và nút thử lại.
             */
            @Override
            public void onError(String message) {
                if (!cleared) placeDetailState.setValue(UiState.error(null, message));
            }
        });
        if (cleared) request.cancel();
    }
    /**
     * Đánh dấu ViewModel đã kết thúc và hủy yêu cầu tải chi tiết đang chạy.
     */
    @Override
    protected void onCleared() { cleared = true; if (request != null) request.cancel(); }
    public static class Factory implements ViewModelProvider.Factory {
        private final PlaceRepository repository;
        /**
         * Lưu các phụ thuộc cần thiết để tạo ViewModel cho màn hình.
         */
        public Factory(PlaceRepository repository) { this.repository = repository; }

        /**
         * Tạo PlaceDetailViewModel với các phụ thuộc đã cung cấp; báo lỗi nếu được yêu cầu loại ViewModel khác.
         */
        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> type) {
            if (type == PlaceDetailViewModel.class) return type.cast(new PlaceDetailViewModel(repository));
            throw new IllegalArgumentException("Unknown ViewModel");
        }
    }
}
