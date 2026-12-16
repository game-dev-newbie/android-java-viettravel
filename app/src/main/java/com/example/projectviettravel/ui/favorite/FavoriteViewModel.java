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
    public FavoriteViewModel(@NonNull Application app) {
        super(app);
        repository = FavoriteRepository.getInstance(app);
    }
    public LiveData<UiState<List<FavoritePlace>>> getState() { return state; }
    public void load() {
        if (cleared || state.getValue().getStatus() == UiState.Status.LOADING) return;
        List<FavoritePlace> old = state.getValue().getData();
        state.setValue(UiState.loading(old));
        read(old);
    }
    private void read(List<FavoritePlace> old) {
        repository.getAll(new FavoriteRepository.FavoriteCallback<>() {
            @Override
            public void onSuccess(List<FavoritePlace> rows) {
                if (!cleared)
                    state.setValue(rows.isEmpty() ? UiState.empty(rows) : UiState.success(rows));
            }

            @Override
            public void onError(String message) {
                if (!cleared) state.setValue(UiState.error(old, message));
            }
        });
    }
    public void remove(String id) {
        if (cleared || state.getValue().getStatus() == UiState.Status.LOADING) return;
        List<FavoritePlace> old = state.getValue().getData();
        state.setValue(UiState.loading(old));
        repository.delete(id, new FavoriteRepository.FavoriteCallback<>() {
            @Override
            public void onSuccess(Boolean ignored) {
                if (!cleared) read(old);
            }

            @Override
            public void onError(String message) {
                if (!cleared) state.setValue(UiState.error(old, message));
            }
        });
    }
    @Override
    protected void onCleared() { cleared = true; }
}
