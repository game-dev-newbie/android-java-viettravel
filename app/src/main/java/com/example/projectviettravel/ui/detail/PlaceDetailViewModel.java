package com.example.projectviettravel.ui.detail;

import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.projectviettravel.data.model.PlaceDetail;
import com.example.projectviettravel.data.repository.FavoriteRepository;
import com.example.projectviettravel.data.repository.PlaceRepository;
import com.example.projectviettravel.utils.UiState;
import retrofit2.Call;

public class PlaceDetailViewModel extends ViewModel {
    private final PlaceRepository repository;
    private final MutableLiveData<UiState<PlaceDetail>> state = new MutableLiveData<>(UiState.idle());
    private Call<?> request;
    private String placeId;
    private boolean cleared;
    private com.example.projectviettravel.data.repository.FavoriteRepository favorites;
    private final MutableLiveData<UiState<Boolean>> favorite = new MutableLiveData<>(UiState.idle());
    public LiveData<UiState<Boolean>> getFavoriteState() { return favorite; }
    public void setFavoriteRepository(com.example.projectviettravel.data.repository.FavoriteRepository repository) { favorites = repository; }
    private FavoriteRepository.FavoriteCallback<Boolean> favoriteCallback(Boolean previous) {
        return new FavoriteRepository.FavoriteCallback<Boolean>() {
            @Override public void onSuccess(Boolean value) { if (!cleared) favorite.setValue(UiState.success(value)); }
            @Override public void onError(String message) { if (!cleared) favorite.setValue(UiState.error(previous, message)); }
        };
    }
    public void refreshFavorite() {
        if (cleared || favorites == null || placeId == null || placeId.trim().isEmpty() || favorite.getValue().getStatus() == UiState.Status.LOADING) return;
        Boolean old = favorite.getValue().getData();
        favorite.setValue(UiState.loading(old));
        favorites.exists(placeId, favoriteCallback(old));
    }
    public void toggleFavorite() {
        if (cleared || favorites == null || state.getValue().getData() == null || favorite.getValue().getStatus() == UiState.Status.LOADING) return;
        if (favorite.getValue().getStatus() != UiState.Status.SUCCESS) { refreshFavorite(); return; }
        Boolean old = favorite.getValue().getData();
        favorite.setValue(UiState.loading(old));
        if (Boolean.TRUE.equals(old)) favorites.delete(placeId, favoriteCallback(old));
        else favorites.insert(com.example.projectviettravel.data.mapper.FavoriteMapper.fromPlace(state.getValue().getData()), favoriteCallback(old));
    }
    public PlaceDetailViewModel(PlaceRepository repository) { this.repository = repository; }
    public LiveData<UiState<PlaceDetail>> getState() { return state; }
    public void load(String id) {
        if (state.getValue().getStatus() != UiState.Status.IDLE) return;
        placeId = id;
        refreshFavorite();
        fetch();
    }
    public void retry() { if (state.getValue().getStatus() == UiState.Status.ERROR) fetch(); }
    private void fetch() {
        if (cleared) return;
        if (placeId == null || placeId.trim().isEmpty()) {
            state.setValue(UiState.error(null, "Mã địa điểm không hợp lệ.")); return;
        }
        state.setValue(UiState.loading(null));
        request = repository.getPlaceDetail(placeId, new PlaceRepository.PlaceDetailCallback() {
            @Override public void onSuccess(PlaceDetail detail) { if (!cleared) state.setValue(UiState.success(detail)); }
            @Override public void onError(String message) { if (!cleared) state.setValue(UiState.error(null, message)); }
        });
        if (cleared) request.cancel();
    }
    @Override protected void onCleared() { cleared = true; if (request != null) request.cancel(); }
    public static class Factory implements ViewModelProvider.Factory {
        private final PlaceRepository repository;
        public Factory(PlaceRepository repository) { this.repository = repository; }
        @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> type) {
            if (type == PlaceDetailViewModel.class) return type.cast(new PlaceDetailViewModel(repository));
            throw new IllegalArgumentException("Unknown ViewModel");
        }
    }
}
