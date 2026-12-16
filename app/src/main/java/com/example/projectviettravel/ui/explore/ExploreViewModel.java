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
    public ExploreViewModel(SavedStateHandle saved, CategoryRepository categoriesState, ProvinceRepository provincesState, PlaceRepository placeRepository) {
        this(saved, categoriesState, provincesState);
        this.placeRepository = placeRepository;
    }
    public ExploreViewModel(SavedStateHandle saved, CategoryRepository categoriesState, ProvinceRepository provincesState) {
        this.saved = saved;
        categoryRepository = categoriesState;
        provinceRepository = provincesState;
    }
    public LiveData<UiState<List<Category>>> getCategoriesState() { return categoriesState; }
    public LiveData<UiState<List<String>>> getProvincesState() { return provincesState; }
    public LiveData<String> getCategorySelection() { return saved.getLiveData("draft_category", null); }
    public LiveData<String> getProvinceSelection() { return saved.getLiveData("draft_province", null); }
    public String getCategoryId() { return saved.get("draft_category"); }
    public String getProvince() { return saved.get("draft_province"); }
    public Boolean getFeatured() { return Boolean.TRUE.equals(saved.get("draft_featured")) ? Boolean.TRUE : null; }
    public void setCategoryId(String value) {
        saved.set("draft_category", value);
        if (categoriesState.getValue().getData() != null) validateCategory();
    }
    public void setProvince(String value) { saved.set("draft_province", value); }
    public void setFeatured(boolean value) { saved.set("draft_featured", value ? Boolean.TRUE : null); }
    public LiveData<UiState<List<Place>>> getPlacesState() { return placesState; }
    public int getDisplayedPage() { return displayedPage; }
    public int getTotalPages() { return pagination == null ? 0 : pagination.getTotalPages(); }
    public int getTotalItems() { return pagination == null ? 0 : pagination.getTotalItems(); }
    public boolean isLoading() { return placesState.getValue().getStatus() == UiState.Status.LOADING; }
    public void loadInitialResults() {
        if (placesState.getValue().getStatus() == UiState.Status.IDLE)
            requestPage(saved.get("result_page") == null ? 1 : saved.get("result_page"), false);
    }
    public void apply() {
        if (isLoading()) return;
        applyDraft();
    }
    private void applyDraft() {
        saved.set("applied_category", getCategoryId());
        saved.set("applied_province", getProvince());
        saved.set("applied_featured", getFeatured());
        requestPage(1, false);
    }
    public void openCategory(String id) {
        setCategoryId(id);
        setProvince(null);
        setFeatured(false);
        applyDraft();
    }
    public void reset() {
        if (isLoading()) return;
        setCategoryId(null);
        setProvince(null);
        setFeatured(false);
        applyDraft();
    }
    public boolean canNext() {
        return !isLoading()
                && pagination != null
                && pagination.isHasNextPage()
                && displayedPage < pagination.getTotalPages();
    }
    public boolean canPrevious() { return !isLoading() && displayedPage > 1; }
    public void next() { if (canNext()) requestPage(displayedPage + 1, true); }
    public void previous() { if (canPrevious()) requestPage(displayedPage - 1, true); }
    public void retryResults() {
        if (placesState.getValue().getStatus() == UiState.Status.ERROR)
            requestPage(requestedPage, true);
    }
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
            @Override public void onSuccess(List<Place> rows, Pagination metadata) {
                if (cleared || version != generation) return;
                displayedPage = page;
                pagination = metadata;
                List<Place> limited = Collections.unmodifiableList(
                        new ArrayList<>(rows.subList(0, Math.min(4, rows.size()))));
                placesState.setValue(limited.isEmpty() ? UiState.empty(limited) : UiState.success(limited));
            }
            @Override public void onError(String message) {
                if (!cleared && version == generation) placesState.setValue(UiState.error(old, message));
            }
        });
        if (cleared || version != generation) call.cancel(); else resultsRequest = call;
    }
    public void loadFilters() {
        if (categoriesState.getValue().getStatus() == UiState.Status.IDLE) loadCategories();
        if (provincesState.getValue().getStatus() == UiState.Status.IDLE) loadProvinces();
    }
    public void retryCategories() {
        if (categoriesState.getValue().getStatus() == UiState.Status.ERROR) loadCategories();
    }
    public void retryProvinces() {
        if (provincesState.getValue().getStatus() == UiState.Status.ERROR) loadProvinces();
    }
    private void validateCategory() {
        String selected = getCategoryId();
        if (selected == null) return;
        for (Category category : categoriesState.getValue().getData())
            if (selected.equals(category.getId())) return;
        saved.set("draft_category", null);
    }
    private void loadCategories() {
        if (cleared) return;
        categoriesState.setValue(UiState.loading(null));
        categoryRequest = categoryRepository.getCategories(new CategoryRepository.CategoryCallback() {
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
            @Override public void onError(String message) {
                if (!cleared) categoriesState.setValue(UiState.error(null, message));
            }
        });
        if (cleared) categoryRequest.cancel();
    }
    private void loadProvinces() {
        if (cleared) return;
        provincesState.setValue(UiState.loading(null));
        provinceRequest = provinceRepository.getProvinces(new ProvinceRepository.ProvinceCallback() {
            @Override public void onSuccess(List<String> result) {
                if (cleared) return;
                List<String> rows = Collections.unmodifiableList(new ArrayList<>(result));
                provincesState.setValue(rows.isEmpty() ? UiState.empty(rows) : UiState.success(rows));
                if (getProvince() != null && !rows.contains(getProvince())) saved.set("draft_province", null);
            }
            @Override public void onError(String message) {
                if (!cleared) provincesState.setValue(UiState.error(null, message));
            }
        });
        if (cleared) provinceRequest.cancel();
    }
    @Override protected void onCleared() {
        cleared = true;
        if (resultsRequest != null) resultsRequest.cancel();
        if (categoryRequest != null) categoryRequest.cancel();
        if (provinceRequest != null) provinceRequest.cancel();
    }
    public static class Factory extends AbstractSavedStateViewModelFactory {
        private final CategoryRepository categories;
        private final ProvinceRepository provinces;
        public Factory(SavedStateRegistryOwner owner, CategoryRepository categories, ProvinceRepository provinces) {
            super(owner, (Bundle) null);
            this.categories = categories;
            this.provinces = provinces;
        }
        @NonNull
        @Override
        protected <T extends ViewModel> T create(@NonNull String key, @NonNull Class<T> type, @NonNull SavedStateHandle handle) {
            if (type == ExploreViewModel.class) return type.cast(new ExploreViewModel(handle, categories, provinces, new PlaceRepository(ApiClient.getService())));
            throw new IllegalArgumentException("Unknown ViewModel");
        }
    }
}
