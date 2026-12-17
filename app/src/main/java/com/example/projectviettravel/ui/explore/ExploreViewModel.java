package com.example.projectviettravel.ui.explore;

import android.os.Bundle;
import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.ApiClient;
import com.example.projectviettravel.data.remote.dto.Pagination;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import androidx.savedstate.SavedStateRegistryOwner;
import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.repository.*;
import com.example.projectviettravel.utils.UiState;
import java.util.*;
import retrofit2.Call;

public class ExploreViewModel extends ViewModel {
    private final SavedStateHandle saved;
    private final CategoryRepository categoryRepository;
    private final ProvinceRepository provinceRepository;
    private final MutableLiveData<UiState<List<Category>>> categoriesState = new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<UiState<List<String>>> provincesState = new MutableLiveData<>(UiState.idle());
    private Call<?> categoryRequest, provinceRequest;
    private boolean cleared;
    private PlaceRepository placeRepository;
    private Call<?> resultsRequest;
    private int generation, requestedPage = 1, displayedPage;
    private Pagination pagination;
    private final MutableLiveData<UiState<List<Place>>> placesState = new MutableLiveData<>(UiState.idle());
    /**
     * Khởi tạo nơi lưu bộ lọc và các repository phục vụ màn hình khám phá.
     */
    public ExploreViewModel(SavedStateHandle saved, CategoryRepository categoriesState, ProvinceRepository provincesState, PlaceRepository placeRepository) {
        this(saved, categoriesState, provincesState);
        this.placeRepository = placeRepository;
    }
    /**
     * Khởi tạo nơi lưu bộ lọc và các repository phục vụ màn hình khám phá.
     */
    public ExploreViewModel(SavedStateHandle saved, CategoryRepository categoriesState, ProvinceRepository provincesState) {
        this.saved = saved;
        categoryRepository = categoriesState;
        provinceRepository = provincesState;
    }
    /**
     * Cung cấp LiveData chứa trạng thái tải danh mục cho bộ lọc.
     */
    public LiveData<UiState<List<Category>>> getCategoriesState() { return categoriesState; }
    /**
     * Cung cấp LiveData chứa trạng thái tải tỉnh/thành phố cho bộ lọc.
     */
    public LiveData<UiState<List<String>>> getProvincesState() { return provincesState; }
    /**
     * Cung cấp LiveData theo dõi danh mục đang chọn trong bộ lọc nháp.
     */
    public LiveData<String> getCategorySelection() { return saved.getLiveData("draft_category", null); }
    /**
     * Cung cấp LiveData theo dõi tỉnh/thành phố đang chọn trong bộ lọc nháp.
     */
    public LiveData<String> getProvinceSelection() { return saved.getLiveData("draft_province", null); }
    /**
     * Trả về mã danh mục đang chọn, chưa nhất thiết đã áp dụng vào kết quả.
     */
    public String getCategoryId() { return saved.get("draft_category"); }
    /**
     * Trả về tỉnh/thành phố đang chọn trong bộ lọc nháp.
     */
    public String getProvince() { return saved.get("draft_province"); }
    /**
     * Trả về true nếu đang chọn chỉ xem địa điểm nổi bật, hoặc null nếu không lọc theo tiêu chí này.
     */
    public Boolean getFeatured() { return Boolean.TRUE.equals(saved.get("draft_featured")) ? Boolean.TRUE : null; }
    /**
     * Lưu danh mục đang chọn và bỏ lựa chọn nếu mã không thuộc danh sách danh mục đã tải.
     */
    public void setCategoryId(String value) {
        saved.set("draft_category", value);
        if (categoriesState.getValue().getData() != null) validateCategory();
    }
    /**
     * Lưu tỉnh/thành phố vào bộ lọc nháp, chờ người dùng áp dụng.
     */
    public void setProvince(String value) { saved.set("draft_province", value); }
    /**
     * Lưu lựa chọn chỉ xem địa điểm nổi bật vào bộ lọc nháp.
     */
    public void setFeatured(boolean value) { saved.set("draft_featured", value ? Boolean.TRUE : null); }
    /**
     * Cung cấp LiveData chứa trạng thái và danh sách địa điểm của trang kết quả.
     */
    public LiveData<UiState<List<Place>>> getPlacesState() { return placesState; }
    /**
     * Trả về số trang đang hiển thị; bằng 0 khi chưa có trang kết quả.
     */
    public int getDisplayedPage() { return displayedPage; }
    /**
     * Trả về tổng số trang do API cung cấp, hoặc 0 khi chưa có thông tin phân trang.
     */
    public int getTotalPages() { return pagination == null ? 0 : pagination.getTotalPages(); }
    /**
     * Trả về tổng số địa điểm khớp bộ lọc, hoặc 0 khi chưa có thông tin phân trang.
     */
    public int getTotalItems() { return pagination == null ? 0 : pagination.getTotalItems(); }
    /**
     * Cho biết danh sách địa điểm có đang được tải hay không.
     */
    public boolean isLoading() { return placesState.getValue().getStatus() == UiState.Status.LOADING; }
    /**
     * Tải trang kết quả đã lưu hoặc trang 1 khi màn hình chưa bắt đầu tải dữ liệu.
     */
    public void loadInitialResults() {
        if (placesState.getValue().getStatus() == UiState.Status.IDLE)
            requestPage(saved.get("result_page") == null ? 1 : saved.get("result_page"), false);
    }
    /**
     * Áp dụng bộ lọc đang chọn nếu hiện tại không có yêu cầu tải kết quả.
     */
    public void apply() {
        if (isLoading()) return;
        applyDraft();
    }
    /**
     * Chép bộ lọc nháp thành bộ lọc áp dụng và tải lại kết quả từ trang 1.
     */
    private void applyDraft() {
        saved.set("applied_category", getCategoryId());
        saved.set("applied_province", getProvince());
        saved.set("applied_featured", getFeatured());
        requestPage(1, false);
    }
    /**
     * Chọn danh mục được mở từ trang chủ, xóa các điều kiện khác và tải trang đầu.
     */
    public void openCategory(String id) {
        setCategoryId(id);
        setProvince(null);
        setFeatured(false);
        applyDraft();
    }
    /**
     * Xóa các lựa chọn lọc và tải trang đầu nếu danh sách hiện không đang tải.
     */
    public void reset() {
        if (isLoading()) return;
        setCategoryId(null);
        setProvince(null);
        setFeatured(false);
        applyDraft();
    }
    /**
     * Kiểm tra có thể chuyển sang trang sau dựa trên trạng thái tải và thông tin phân trang.
     */
    public boolean canNext() {
        return !isLoading()
                && pagination != null
                && pagination.isHasNextPage()
                && displayedPage < pagination.getTotalPages();
    }
    /**
     * Kiểm tra có thể quay về trang trước khi không đang tải và trang hiện tại lớn hơn 1.
     */
    public boolean canPrevious() { return !isLoading() && displayedPage > 1; }
    /**
     * Tải trang kế tiếp nếu còn trang, đồng thời giữ kết quả cũ trong lúc chờ.
     */
    public void next() { if (canNext()) requestPage(displayedPage + 1, true); }
    /**
     * Tải trang trước nếu có, đồng thời giữ kết quả cũ trong lúc chờ.
     */
    public void previous() { if (canPrevious()) requestPage(displayedPage - 1, true); }
    /**
     * Tải lại đúng trang đã yêu cầu khi lần tải kết quả trước gặp lỗi.
     */
    public void retryResults() {
        if (placesState.getValue().getStatus() == UiState.Status.ERROR)
            requestPage(requestedPage, true);
    }
    /**
     * Tải một trang theo bộ lọc đã áp dụng, giới hạn 4 địa điểm và bỏ qua phản hồi của yêu cầu cũ.
     */
    private void requestPage(int page, boolean retain) {
        if (cleared) return;
        int version = ++generation;
        if (resultsRequest != null) resultsRequest.cancel();
        requestedPage = page;
        List<Place> old = retain ? placesState.getValue().getData() : null;
        if (!retain) { displayedPage = 0; pagination = null; }
        saved.set("result_page", page);
        placesState.setValue(UiState.loading(old));

        Call<?> call = placeRepository.getPlaces(
                saved.get("applied_category"),
                saved.get("applied_province"),
                null,
                saved.get("applied_featured"),
                page,
                4,
                new PlaceRepository.PlacesCallback() {
            /**
             * Nhận trang hiện tại, lưu thông tin phân trang và hiển thị tối đa 4 địa điểm nếu phản hồi còn hiệu lực.
             */
            @Override public void onSuccess(List<Place> rows, Pagination metadata) {
                if (cleared || version != generation) return;
                displayedPage = page;
                pagination = metadata;
                List<Place> limited = Collections.unmodifiableList(
                        new ArrayList<>(rows.subList(0, Math.min(4, rows.size()))));
                placesState.setValue(limited.isEmpty() ? UiState.empty(limited) : UiState.success(limited));
            }
            /**
             * Cập nhật lỗi của lượt tải hiện tại và giữ dữ liệu trước đó nếu có.
             */
            @Override public void onError(String message) {
                if (!cleared && version == generation) placesState.setValue(UiState.error(old, message));
            }
        });
        if (cleared || version != generation) call.cancel(); else resultsRequest = call;
    }
    /**
     * Tải danh mục và tỉnh/thành phố nếu từng nguồn dữ liệu chưa được tải.
     */
    public void loadFilters() {
        if (categoriesState.getValue().getStatus() == UiState.Status.IDLE) loadCategories();
        if (provincesState.getValue().getStatus() == UiState.Status.IDLE) loadProvinces();
    }
    /**
     * Thử tải lại danh mục khi nguồn dữ liệu này đang báo lỗi.
     */
    public void retryCategories() {
        if (categoriesState.getValue().getStatus() == UiState.Status.ERROR) loadCategories();
    }
    /**
     * Thử tải lại tỉnh/thành phố khi nguồn dữ liệu này đang báo lỗi.
     */
    public void retryProvinces() {
        if (provincesState.getValue().getStatus() == UiState.Status.ERROR) loadProvinces();
    }
    /**
     * Xóa lựa chọn danh mục nháp nếu mã đã lưu không còn trong danh sách hợp lệ.
     */
    private void validateCategory() {
        String selected = getCategoryId();
        if (selected == null) return;
        for (Category category : categoriesState.getValue().getData())
            if (selected.equals(category.getId())) return;
        saved.set("draft_category", null);
    }
    /**
     * Tải danh mục, loại mục thiếu mã hoặc tên, gộp mã trùng và kiểm tra lại lựa chọn đã lưu.
     */
    private void loadCategories() {
        if (cleared) return;
        categoriesState.setValue(UiState.loading(null));
        categoryRequest = categoryRepository.getCategories(new CategoryRepository.CategoryCallback() {
            /**
             * Lọc danh mục thiếu mã hoặc tên, gộp mã trùng và cập nhật danh sách cùng lựa chọn hợp lệ.
             */
            @Override public void onSuccess(List<Category> result) {
                if (cleared) return;
                Map<String, Category> valid = new LinkedHashMap<>();
                for (Category c : result) {
                    if (c != null && c.getId() != null && !c.getId().trim().isEmpty()
                            && c.getName() != null && !c.getName().trim().isEmpty()) valid.put(c.getId(), c);
                }
                List<Category> rows = Collections.unmodifiableList(new ArrayList<>(valid.values()));
                categoriesState.setValue(rows.isEmpty() ? UiState.empty(rows) : UiState.success(rows));
                validateCategory();
            }
            /**
             * Thông báo lỗi tải danh mục nếu ViewModel còn hoạt động.
             */
            @Override public void onError(String message) {
                if (!cleared) categoriesState.setValue(UiState.error(null, message));
            }
        });
        if (cleared) categoryRequest.cancel();
    }
    /**
     * Tải tỉnh/thành phố và xóa lựa chọn đã lưu nếu không còn trong danh sách trả về.
     */
    private void loadProvinces() {
        if (cleared) return;
        provincesState.setValue(UiState.loading(null));
        provinceRequest = provinceRepository.getProvinces(new ProvinceRepository.ProvinceCallback() {
            /**
             * Cập nhật danh sách tỉnh/thành phố và xóa lựa chọn cũ nếu không còn hợp lệ.
             */
            @Override public void onSuccess(List<String> result) {
                if (cleared) return;
                List<String> rows = Collections.unmodifiableList(new ArrayList<>(result));
                provincesState.setValue(rows.isEmpty() ? UiState.empty(rows) : UiState.success(rows));
                if (getProvince() != null && !rows.contains(getProvince())) saved.set("draft_province", null);
            }
            /**
             * Thông báo lỗi tải tỉnh/thành phố nếu ViewModel còn hoạt động.
             */
            @Override public void onError(String message) {
                if (!cleared) provincesState.setValue(UiState.error(null, message));
            }
        });
        if (cleared) provinceRequest.cancel();
    }
    /**
     * Đánh dấu ViewModel đã kết thúc và hủy các yêu cầu tải bộ lọc, kết quả.
     */
    @Override protected void onCleared() {
        cleared = true;
        if (resultsRequest != null) resultsRequest.cancel();
        if (categoryRequest != null) categoryRequest.cancel();
        if (provinceRequest != null) provinceRequest.cancel();
    }
    public static class Factory extends AbstractSavedStateViewModelFactory {
        private final CategoryRepository categories;
        private final ProvinceRepository provinces;
        /**
         * Lưu các phụ thuộc cần thiết để tạo ViewModel cho màn hình.
         */
        public Factory(SavedStateRegistryOwner owner, CategoryRepository categories, ProvinceRepository provinces) {
            super(owner, (Bundle) null);
            this.categories = categories;
            this.provinces = provinces;
        }
        /**
         * Tạo ExploreViewModel với các phụ thuộc đã cung cấp; báo lỗi nếu được yêu cầu loại ViewModel khác.
         */
        @NonNull
        @Override
        protected <T extends ViewModel> T create(@NonNull String key, @NonNull Class<T> type, @NonNull SavedStateHandle handle) {
            if (type == ExploreViewModel.class) return type.cast(new ExploreViewModel(handle, categories, provinces, new PlaceRepository(ApiClient.getService())));
            throw new IllegalArgumentException("Unknown ViewModel");
        }
    }
}
