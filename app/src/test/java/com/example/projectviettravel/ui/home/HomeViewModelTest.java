package com.example.projectviettravel.ui.home;

import static org.junit.Assert.*;

import androidx.arch.core.executor.ArchTaskExecutor;
import androidx.arch.core.executor.TaskExecutor;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelStore;

import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.data.remote.dto.PaginatedResponse;
import com.example.projectviettravel.data.repository.PlaceRepository;
import com.example.projectviettravel.support.ControllablePlacesService.PendingCall;
import com.example.projectviettravel.utils.UiState;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;

public class HomeViewModelTest {
    private FakeRepository repository;
    private FakeCategories categories;
    private HomeViewModel model;
    private ViewModelStore store;
    private Observer<UiState<List<Place>>> observer;
    private List<UiState.Status> statuses;

    @Before
    public void setUp() {
        // LiveData runs synchronously, without adding a mocking/test dependency.
        ArchTaskExecutor.getInstance().setDelegate(new TaskExecutor() {
            @Override public void executeOnDiskIO(Runnable runnable) { runnable.run(); }
            @Override public void postToMainThread(Runnable runnable) { runnable.run(); }
            @Override public boolean isMainThread() { return true; }
        });
        repository = new FakeRepository();
        categories = new FakeCategories();
        model = new HomeViewModel(repository, categories);
        store = new ViewModelStore();
        store.put("home", model);
        statuses = new ArrayList<>();
        observer = state -> statuses.add(state.getStatus());
        model.getCategoryPlacesUiState("nature").observeForever(observer);
    }

    @After
    public void tearDown() {
        model.getCategoryPlacesUiState("nature").removeObserver(observer);
        store.clear();
        ArchTaskExecutor.getInstance().setDelegate(null);
    }

    @Test
    public void initialLoadMovesFromIdleThroughLoadingToSuccess() {
        assertStatus(UiState.Status.IDLE);
        model.loadCategoryPlaces("nature");
        assertStatus(UiState.Status.LOADING);
        repository.success(0, places(4));
        assertStatus(UiState.Status.SUCCESS);
        assertEquals(4, state().getData().size());
        assertEquals(java.util.Arrays.asList(UiState.Status.IDLE,
                UiState.Status.LOADING, UiState.Status.SUCCESS), statuses);
    }

    @Test
    public void repeatedLoadAndRetryWhileLoadingSendOnlyOneRequest() {
        model.loadCategoryPlaces("nature");
        for (int i = 0; i < 10; i++) {
            model.loadCategoryPlaces("nature");
            model.retryCategory("nature");
        }
        assertEquals(1, repository.requests.size());
        PendingCall request = repository.requests.get(0);
        assertEquals("nature", request.category);
        assertEquals(Integer.valueOf(1), request.page);
        assertEquals(Integer.valueOf(4), request.limit);
        assertNull(request.featured);
        assertNull(request.province);
        assertNull(request.search);
    }

    @Test
    public void successfulEmptyResultIsCachedAcrossReobservation() {
        model.loadCategoryPlaces("nature");
        repository.success(0, Collections.emptyList());
        assertStatus(UiState.Status.EMPTY);
        model.getCategoryPlacesUiState("nature").removeObserver(observer);
        model.getCategoryPlacesUiState("nature").observeForever(observer);
        model.loadCategoryPlaces("nature");
        assertEquals(1, repository.requests.size());
        assertStatus(UiState.Status.EMPTY);
    }

    @Test
    public void successfulDataSurvivesViewRecreationWithoutReload() {
        model.loadCategoryPlaces("nature");
        repository.success(0, places(4));
        List<Place> original = state().getData();
        model.getCategoryPlacesUiState("nature").removeObserver(observer);
        model.getCategoryPlacesUiState("nature").observeForever(observer);
        model.loadCategoryPlaces("nature");
        assertEquals(1, repository.requests.size());
        assertSame(original, state().getData());
    }

    @Test
    public void firstFailureRequiresExplicitRetryAndDoesNotMarkLoaded() {
        model.loadCategoryPlaces("nature");
        repository.failure(0, "Offline");
        assertStatus(UiState.Status.ERROR);
        assertNull(state().getData());
        model.loadCategoryPlaces("nature");
        assertEquals(1, repository.requests.size());
        model.retryCategory("nature");
        assertEquals(2, repository.requests.size());
        assertStatus(UiState.Status.LOADING);
        assertNull(state().getMessage());
        repository.success(1, places(2));
        assertStatus(UiState.Status.SUCCESS);
    }

    @Test
    public void refreshKeepsCachedCardsDuringLoadingAndFailure() {
        model.loadCategoryPlaces("nature");
        repository.success(0, places(4));
        List<Place> original = state().getData();
        model.retryCategory("nature");
        assertStatus(UiState.Status.LOADING);
        assertSame(original, state().getData());
        repository.failure(1, "Timeout");
        assertStatus(UiState.Status.ERROR);
        assertSame(original, state().getData());
        assertEquals("Timeout", state().getMessage());
        model.retryCategory("nature");
        repository.success(2, Collections.emptyList());
        assertStatus(UiState.Status.EMPTY);
        assertTrue(state().getData().isEmpty());
    }

    @Test
    public void homeCapsResultsAtFourWithoutMutatingRepositoryList() {
        List<Place> result = places(6);
        model.loadCategoryPlaces("nature");
        repository.success(0, result);
        assertEquals(4, state().getData().size());
        assertEquals(6, result.size());
        result.clear();
        assertEquals(4, state().getData().size());
    }

    @Test public void allSectionsLoadIndependentlyAndMissingCategoriesStayIdle() {
        model.loadHome();
        assertEquals(1, repository.requests.size());
        assertEquals(Boolean.TRUE, repository.requests.get(0).featured);
        assertEquals(Integer.valueOf(5), repository.requests.get(0).limit);
        categories.success("nature", "history", "beach");
        assertEquals(4, repository.requests.size());
        repository.success(3, places(4));
        repository.failure(2, "Offline");
        repository.success(1, places(6));
        assertEquals(UiState.Status.SUCCESS, state().getStatus());
        assertEquals(4, state().getData().size());
        assertEquals(UiState.Status.ERROR, model.getCategoryPlacesUiState("history").getValue().getStatus());
        assertEquals(UiState.Status.SUCCESS, model.getCategoryPlacesUiState("beach").getValue().getStatus());
        model.retryCategory("history");
        model.retryCategory("history");
        assertEquals(5, repository.requests.size());
        assertEquals("history", repository.requests.get(4).category);
        model.loadHome();
        assertEquals(5, repository.requests.size());
    }

    @Test public void missingCategoryDoesNotTriggerRequest() {
        model.loadHome();
        categories.success("beach");
        assertEquals(2, repository.requests.size());
        assertEquals(UiState.Status.IDLE, state().getStatus());
        assertEquals("beach", repository.requests.get(1).category);
    }

    @Test public void catalogFailureDoesNotBlockBannerAndRetryIsDeduplicated() {
        model.loadHome();
        categories.categoryCallback.onError("Offline");
        repository.success(0, places(8));
        assertEquals(5, model.getBanner().getValue().getData().size());
        model.retryCatalog();
        model.retryCatalog();
        assertEquals(2, categories.count);
        categories.success("nature");
        assertEquals(2, repository.requests.size());
    }

    @Test public void bannerHandlesEmptySingleAndFiveItems() {
        model.loadHome();
        repository.success(0, places(0));
        assertEquals(UiState.Status.EMPTY, model.getBanner().getValue().getStatus());
        model.loadHome();
        assertEquals(1, repository.requests.size());
        model.retryBanner();
        repository.success(1, places(1));
        assertEquals(1, model.getBanner().getValue().getData().size());
        model.retryBanner();
        repository.success(2, places(5));
        assertEquals(5, model.getBanner().getValue().getData().size());
    }

    @Test public void clearingCancelsEveryFeedAndCatalog() {
        model.loadHome();
        categories.success("nature", "history", "beach");
        store.clear();
        for (PendingCall request : repository.requests) assertTrue(request.isCanceled());
        assertTrue(categories.call.isCanceled());
        categories.success("nature");
        repository.success(0, places(5));
        assertEquals(UiState.Status.LOADING, model.getBanner().getValue().getStatus());
    }

    private static class FakeCategories extends com.example.projectviettravel.data.repository.CategoryRepository {
        CategoryCallback categoryCallback;
        int count;
        PendingCall call;
        FakeCategories() { super(null); }
        @Override public Call<ApiResponse<List<Category>>> getCategories(CategoryCallback callback) {
            this.categoryCallback = callback;
            count++;
            call = new PendingCall(null, null, null, null, 1, 4);
            return call;
        }
        void success(String... ids) {
            List<com.example.projectviettravel.data.model.Category> rows = new ArrayList<>();
            for (String id : ids) {
                com.example.projectviettravel.data.model.Category c = new com.example.projectviettravel.data.model.Category();
                c.setId(id); c.setName("Title " + id); rows.add(c);
            }
            categoryCallback.onSuccess(rows);
        }
    }

    @Test
    public void clearingViewModelCancelsAndRejectsLateCallbacks() {
        model.loadCategoryPlaces("nature");
        UiState<List<Place>> original = state();
        store.clear();
        assertTrue(repository.requests.get(0).isCanceled());
        repository.success(0, places(4));
        repository.failure(0, "Late failure");
        assertSame(original, state());
        model.retryCategory("nature");
        assertEquals(1, repository.requests.size());
    }

    @Test
    public void immediatelyCompletedRequestCanBeRetried() {
        repository.completeImmediately = true;
        model.loadCategoryPlaces("nature");
        assertStatus(UiState.Status.EMPTY);
        model.retryCategory("nature");
        assertStatus(UiState.Status.EMPTY);
        assertEquals(2, repository.requests.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void blankCategoryDoesNotSendRequest() {
        model.loadCategoryPlaces(" ");
    }

    private UiState<List<Place>> state() {
        return model.getCategoryPlacesUiState("nature").getValue();
    }

    private void assertStatus(UiState.Status expected) {
        assertEquals(expected, state().getStatus());
    }

    private static List<Place> places(int count) {
        List<Place> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Place place = new Place();
            place.setId("place_" + i);
            place.setName("Place " + i);
            result.add(place);
        }
        return result;
    }

    private static final class FakeRepository extends PlaceRepository {
        final List<PendingCall> requests = new ArrayList<>();
        final List<PlacesCallback> callbacks = new ArrayList<>();
        boolean completeImmediately;

        FakeRepository() {
            super(null);
        }

        @Override
        public Call<PaginatedResponse<Place>> getPlaces(String category, String province,
                String search, Boolean featured, int page, int limit, PlacesCallback callback) {
            PendingCall call = new PendingCall(category, province, search, featured, page, limit);
            requests.add(call);
            callbacks.add(callback);
            if (completeImmediately) {
                callback.onSuccess(Collections.emptyList(), null);
            }
            return call;
        }

        void success(int index, List<Place> places) {
            callbacks.get(index).onSuccess(places, null);
        }

        void failure(int index, String message) {
            callbacks.get(index).onError(message);
        }
    }
}
