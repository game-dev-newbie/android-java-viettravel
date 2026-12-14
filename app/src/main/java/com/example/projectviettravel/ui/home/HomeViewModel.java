package com.example.projectviettravel.ui.home;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.dto.Pagination;
import com.example.projectviettravel.data.repository.PlaceRepository;

import java.util.ArrayList;
import java.util.List;

public class HomeViewModel extends ViewModel {
    private final PlaceRepository placeRepository;
    private final MutableLiveData<List<Place>> places = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public HomeViewModel(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    public LiveData<List<Place>> getPlaces() {
        return places;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getError() {
        return error;
    }
    public void loadPlaces(String categoryId) {
        loading.setValue(true);
        error.setValue(null);

        placeRepository.getPlaces(categoryId, null, null, null, 1, 4,
                new PlaceRepository.PlacesCallback() {
                    @Override
                    public void onSuccess(List<Place> result, Pagination pagination) {
                        places.setValue(result);
                        loading.setValue(false);
                    }

                    @Override
                    public void onError(String message) {
                        error.setValue(message);
                        loading.setValue(false);
                    }
                });
    }
    public static class Factory implements ViewModelProvider.Factory {
        private final PlaceRepository repository;

        public Factory(PlaceRepository repository) {
            this.repository = repository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(HomeViewModel.class)) {
                return modelClass.cast(new HomeViewModel(repository));
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
}