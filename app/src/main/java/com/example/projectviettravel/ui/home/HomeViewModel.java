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

    public HomeViewModel(PlaceRepository places, CategoryRepository categories) {
        this.places = places;
        this.categories = categories;
        for (String id : CATEGORY_IDS) sections.put(id, new Feed());
    }

    public LiveData<UiState<Map<String, String>>> getCatalog() { return catalog; }

    public LiveData<UiState<List<Place>>> getBanner() { return banner.state; }

    public LiveData<UiState<List<Place>>> getCategoryPlacesUiState(String id) { return section(id).state; }

    private Feed section(String id) {
        Feed feed = sections.get(id);
        if (feed == null) throw new IllegalArgumentException("Unknown Home category: " + id);
        return feed;
    }

    public void loadHome() {
        loadFeed(banner, null, false);
        if (catalog.getValue().getStatus() == UiState.Status.IDLE) loadCatalog();
    }

    public void retryCatalog() {
        if (catalog.getValue().getStatus() == UiState.Status.ERROR) loadCatalog();
    }

    // Hàm nhận kết quả response sau khi gọi endpoint api/v1/categories thông qua
    // repository và thiết lập trạng thái tương ứng cho LiveData của catalog để phục vụ Fragment
    private void loadCatalog() {
        if (cleared) return;
        catalog.setValue(UiState.loading(null));

        catalogRequest = categories.getCategories(new CategoryRepository.CategoryCallback() {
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

            @Override
            public void onError(String message) {
                if (!cleared) catalog.setValue(UiState.error(null, message));
            }
        });
    }

    // Gọi API
    public void loadCategoryPlaces(String id) { loadFeed(section(id), id, false); }

    public void retryCategory(String id) { loadFeed(section(id), id, true); }

    public void retryBanner() { loadFeed(banner, null, true); }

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
                    @Override
                    public void onSuccess(List<Place> result, Pagination pagination) {
                        if (cleared || feed.generation != generation) return;
                        List<Place> rows = Collections.unmodifiableList(
                                new ArrayList<>(result.subList(0, Math.min(result.size(), limit))));
                        feed.state.setValue(rows.isEmpty() ? UiState.empty(rows) : UiState.success(rows));
                    }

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

        public Factory(PlaceRepository places, CategoryRepository categories) {
            this.places = places;
            this.categories = categories;
        }

        @Override @NonNull
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass == HomeViewModel.class) return modelClass.cast(new HomeViewModel(places, categories));
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}
