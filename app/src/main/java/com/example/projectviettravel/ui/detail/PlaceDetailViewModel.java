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
    public LiveData<UiState<Boolean>> getFavoriteState() { return favoriteState; }
    public void setFavoriteRepository(FavoriteRepository repository) { favoriteRepository = repository; }
    public PlaceDetailViewModel(PlaceRepository placeRepository) { this.placeRepository = placeRepository; }
    public LiveData<UiState<PlaceDetail>> getPlaceDetailState() { return placeDetailState; }
    private FavoriteRepository.FavoriteCallback<Boolean> favoriteCallback(Boolean previous) {
        return new FavoriteRepository.FavoriteCallback<>() {
            @Override
            public void onSuccess(Boolean value) {
                if (!cleared) favoriteState.setValue(UiState.success(value));
            }

            @Override
            public void onError(String message) {
                if (!cleared) favoriteState.setValue(UiState.error(previous, message));
            }
        };
    }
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

    public void load(String id) {
        if (placeDetailState.getValue().getStatus() != UiState.Status.IDLE) return;
        placeId = id;
        refreshFavorite();
        fetch();
    }
    public void retry() { if (placeDetailState.getValue().getStatus() == UiState.Status.ERROR) fetch(); }
    private void fetch() {
        if (cleared) return;
        if (placeId == null || placeId.trim().isEmpty()) {
            placeDetailState.setValue(UiState.error(null, "Mã địa điểm không hợp lệ.")); return;
        }
        placeDetailState.setValue(UiState.loading(null));
        request = placeRepository.getPlaceDetail(placeId, new PlaceRepository.PlaceDetailCallback() {
            @Override
            public void onSuccess(PlaceDetail detail) {
                if (!cleared) placeDetailState.setValue(UiState.success(detail));
            }

            @Override
            public void onError(String message) {
                if (!cleared) placeDetailState.setValue(UiState.error(null, message));
            }
        });
        if (cleared) request.cancel();
    }
    @Override
    protected void onCleared() { cleared = true; if (request != null) request.cancel(); }
    public static class Factory implements ViewModelProvider.Factory {
        private final PlaceRepository repository;
        public Factory(PlaceRepository repository) { this.repository = repository; }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> type) {
            if (type == PlaceDetailViewModel.class) return type.cast(new PlaceDetailViewModel(repository));
            throw new IllegalArgumentException("Unknown ViewModel");
        }
    }
}
