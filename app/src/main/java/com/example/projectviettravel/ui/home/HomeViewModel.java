package com.example.projectviettravel.ui.home;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.dto.Pagination;
import com.example.projectviettravel.data.repository.CategoryRepository;
import com.example.projectviettravel.data.repository.PlaceRepository;
import com.example.projectviettravel.utils.UiState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;

public class HomeViewModel extends ViewModel {
    static final List<String> CATEGORY_IDS = Collections.
            unmodifiableList(Arrays.asList("nature", "history", "beach"));
    private final PlaceRepository places;
    private final CategoryRepository categories;
    private final MutableLiveData<UiState<Map<String, String>>> catalog = new MutableLiveData<>(UiState.idle());
    private final Map<String, Feed> sections = new LinkedHashMap<>();
    private final Feed banner = new Feed();
    private Call<?> catalogRequest;
    private boolean cleared;

    private static final class Feed {
        final MutableLiveData<UiState<List<Place>>> state = new MutableLiveData<>(UiState.idle());
        Call<?> request;
        int generation;
    }

    /**
     * Khởi tạo các repository và trạng thái riêng cho ba nhóm địa điểm trên trang chủ.
     */
    public HomeViewModel(PlaceRepository places, CategoryRepository categories) {
        this.places = places;
        this.categories = categories;
        for (String id : CATEGORY_IDS) sections.put(id, new Feed());
    }

    /**
     * Cung cấp LiveData chứa tên các danh mục được phép hiển thị trên trang chủ.
     */
    public LiveData<UiState<Map<String, String>>> getCatalog() { return catalog; }

    /**
     * Cung cấp LiveData chứa trạng thái tải và danh sách địa điểm nổi bật của banner.
     */
    public LiveData<UiState<List<Place>>> getBanner() { return banner.state; }

    /**
     * Cung cấp LiveData của nhóm địa điểm ứng với mã danh mục.
     */
    public LiveData<UiState<List<Place>>> getCategoryPlacesUiState(String id) { return section(id).state; }

    /**
     * Lấy bộ dữ liệu của một nhóm trên trang chủ; báo lỗi nếu mã danh mục không được hỗ trợ.
     */
    private Feed section(String id) {
        Feed feed = sections.get(id);
        if (feed == null) throw new IllegalArgumentException("Unknown Home category: " + id);
        return feed;
    }

    /**
     * Bắt đầu tải banner và tải danh mục nếu trang chủ chưa có dữ liệu.
     */
    public void loadHome() {
        loadFeed(banner, null, false);
        if (catalog.getValue().getStatus() == UiState.Status.IDLE) loadCatalog();
    }

    /**
     * Tải lại danh mục khi lần tải trước gặp lỗi.
     */
    public void retryCatalog() {
        if (catalog.getValue().getStatus() == UiState.Status.ERROR) loadCatalog();
    }

    // Hàm nhận kết quả response sau khi gọi endpoint api/v1/categories thông qua
    // repository và thiết lập trạng thái tương ứng cho LiveData của catalog để phục vụ Fragment
    /**
     * Tải danh mục từ API, cập nhật tên các nhóm hợp lệ và bắt đầu tải địa điểm cho từng nhóm.
     */
    private void loadCatalog() {
        if (cleared) return;
        catalog.setValue(UiState.loading(null));

        catalogRequest = categories.getCategories(new CategoryRepository.CategoryCallback() {
            /**
             * Giữ tên các danh mục hợp lệ của trang chủ, cập nhật trạng thái danh mục và tải địa điểm cho những nhóm có dữ liệu.
             */
            @Override
            public void onSuccess(List<Category> result) {
                if (cleared) return;
                Map<String, String> titles = new LinkedHashMap<>();
                for (Category category : result) {
                    if (category != null
                            && sections.containsKey(category.getId())
                            && category.getName() != null
                            && !category.getName().trim().isEmpty()) {
                        titles.put(category.getId(), category.getName().trim());
                    }
                }
                Map<String, String> available = Collections.unmodifiableMap(titles);
                catalog.setValue(available.isEmpty() ? UiState.empty(available) : UiState.success(available));
                for (String id : CATEGORY_IDS) {
                    if (available.containsKey(id)) loadCategoryPlaces(id);
                }
            }

            /**
             * Cập nhật lỗi tải danh mục nếu ViewModel chưa bị giải phóng.
             */
            @Override
            public void onError(String message) {
                if (!cleared) catalog.setValue(UiState.error(null, message));
            }
        });
    }

    // Gọi API
    /**
     * Tải địa điểm của một danh mục nếu nhóm đó chưa được tải.
     */
    public void loadCategoryPlaces(String id) { loadFeed(section(id), id, false); }

    /**
     * Yêu cầu tải lại địa điểm của nhóm đã chọn, trừ khi nhóm đang tải.
     */
    public void retryCategory(String id) { loadFeed(section(id), id, true); }

    /**
     * Yêu cầu tải lại các địa điểm nổi bật cho banner.
     */
    public void retryBanner() { loadFeed(banner, null, true); }

    /**
     * Tải tối đa 5 địa điểm cho banner hoặc 4 địa điểm cho một nhóm; giữ dữ liệu cũ khi tải và bỏ qua phản hồi đã lỗi thời.
     */
    private void loadFeed(Feed feed, String category, boolean retry) {
        UiState<List<Place>> previous = feed.state.getValue();
        if (cleared || previous.getStatus() == UiState.Status.LOADING
                || (!retry && previous.getStatus() != UiState.Status.IDLE)) return;

        int generation = ++feed.generation;
        int limit = category == null ? 5 : 4;
        feed.state.setValue(UiState.loading(previous.getData()));

        Call<?> request = places.getPlaces(
                category,
                null,
                null,
                category == null ? Boolean.TRUE : null,
                1,
                limit,
                new PlaceRepository.PlacesCallback() {
                    /**
                     * Bỏ qua phản hồi cũ, giới hạn số địa điểm theo nhóm hoặc banner và cập nhật trạng thái có dữ liệu hoặc rỗng.
                     */
                    @Override
                    public void onSuccess(List<Place> result, Pagination pagination) {
                        if (cleared || feed.generation != generation) return;
                        List<Place> rows = Collections.unmodifiableList(
                                new ArrayList<>(result.subList(0, Math.min(result.size(), limit))));
                        feed.state.setValue(rows.isEmpty() ? UiState.empty(rows) : UiState.success(rows));
                    }

                    /**
                     * Ghi nhận lỗi cho đúng lượt tải hiện tại và giữ lại dữ liệu cũ của nhóm hoặc banner.
                     */
                    @Override
                    public void onError(String message) {
                        if (!cleared && feed.generation == generation) {
                            feed.state.setValue(UiState.error(previous.getData(), message));
                        }
                    }
                });
        if (cleared || feed.generation != generation) request.cancel();
        else feed.request = request;
    }

    /**
     * Đánh dấu ViewModel đã kết thúc và hủy yêu cầu tải danh mục, banner cùng các nhóm địa điểm.
     */
    @Override
    protected void onCleared() {
        cleared = true;
        if (catalogRequest != null) catalogRequest.cancel();
        if (banner.request != null) banner.request.cancel();
        for (Feed feed : sections.values()) {
            if (feed.request != null) feed.request.cancel();
        }
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final PlaceRepository places;
        private final CategoryRepository categories;

        /**
         * Lưu các phụ thuộc cần thiết để tạo ViewModel cho màn hình.
         */
        public Factory(PlaceRepository places, CategoryRepository categories) {
            this.places = places;
            this.categories = categories;
        }

        /**
         * Tạo HomeViewModel với các phụ thuộc đã cung cấp; báo lỗi nếu được yêu cầu loại ViewModel khác.
         */
        @Override @NonNull
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass == HomeViewModel.class) return modelClass.cast(new HomeViewModel(places, categories));
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
