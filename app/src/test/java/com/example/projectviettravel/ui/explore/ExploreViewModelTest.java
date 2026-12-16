package com.example.projectviettravel.ui.explore;

import androidx.arch.core.executor.*;
import androidx.lifecycle.*;
import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.data.repository.*;
import com.example.projectviettravel.support.ControllablePlacesService.PendingCall;
import com.example.projectviettravel.utils.UiState;
import org.junit.*;
import java.util.*;
import retrofit2.Call;
import static org.junit.Assert.*;

public class ExploreViewModelTest {
    private Categories categories;
    private Provinces provinces;
    private ExploreViewModel model;
    private ViewModelStore store;
    private SavedStateHandle saved;
    private Places places;
    @Before public void setup() {
        ArchTaskExecutor.getInstance().setDelegate(new TaskExecutor() {
            @Override public void executeOnDiskIO(Runnable r) { r.run(); }
            @Override public void postToMainThread(Runnable r) { r.run(); }
            @Override public boolean isMainThread() { return true; }
        });
        saved = new SavedStateHandle();
        categories = new Categories(); provinces = new Provinces();
        places = new Places();
        model = new ExploreViewModel(saved, categories, provinces, places);
        store = new ViewModelStore(); store.put("explore", model);
    }
    @After public void teardown() { store.clear(); ArchTaskExecutor.getInstance().setDelegate(null); }
    @Test public void loadsIndependentlyAndRetriesOnlyFailedSource() {
        model.loadFilters(); model.loadFilters();
        assertEquals(1, categories.count); assertEquals(1, provinces.count);
        categories.categoryCallback.onError("Offline");
        provinces.provinceCallback.onSuccess(Arrays.asList("Huế", "Đà Nẵng"));
        assertEquals(UiState.Status.ERROR, model.getCategoriesState().getValue().getStatus());
        assertEquals(UiState.Status.SUCCESS, model.getProvincesState().getValue().getStatus());
        model.retryCategories(); model.retryCategories(); model.retryProvinces();
        assertEquals(2, categories.count); assertEquals(1, provinces.count);
        categories.categoryCallback.onSuccess(Collections.singletonList(category("history", "Lịch sử")));
        assertEquals(UiState.Status.SUCCESS, model.getCategoriesState().getValue().getStatus());
    }
    @Test public void provinceErrorDoesNotDiscardCategoryOrSelection() {
        model.loadFilters();
        categories.categoryCallback.onSuccess(Collections.singletonList(category("nature", "Thiên nhiên")));
        model.setCategoryId("nature");
        provinces.provinceCallback.onError("Timeout");
        model.retryProvinces();
        assertEquals("nature", model.getCategoryId());
        assertEquals(1, categories.count); assertEquals(2, provinces.count);
    }
    @Test public void bothErrorsCanRetryAndEmptyResponsesAreCached() {
        model.loadFilters();
        categories.categoryCallback.onError("Offline"); provinces.provinceCallback.onError("Offline");
        model.retryCategories(); model.retryProvinces();
        categories.categoryCallback.onSuccess(Collections.emptyList());
        provinces.provinceCallback.onSuccess(Collections.emptyList());
        model.loadFilters();
        assertEquals(2, categories.count); assertEquals(2, provinces.count);
        assertEquals(UiState.Status.EMPTY, model.getCategoriesState().getValue().getStatus());
        assertEquals(UiState.Status.EMPTY, model.getProvincesState().getValue().getStatus());
    }
    @Test public void incomingIdWaitsForApiAndUsesIdInsteadOfLabelOrPosition() {
        model.setCategoryId("beach");
        model.loadFilters();
        assertEquals("beach", model.getCategoryId());
        categories.categoryCallback.onSuccess(Arrays.asList(category("beach", "Biển đảo"), category("nature", "Thiên nhiên")));
        assertEquals("beach", model.getCategoryId());
        model.setCategoryId("missing");
        assertNull(model.getCategoryId());
    }
    @Test public void savedDraftRestoresAndAllValuesAreNull() {
        model.setCategoryId("nature"); model.setProvince("Đà Nẵng"); model.setFeatured(true);
        ExploreViewModel restored = new ExploreViewModel(saved, categories, provinces);
        assertEquals("nature", restored.getCategoryId()); assertEquals("Đà Nẵng", restored.getProvince());
        assertEquals(Boolean.TRUE, restored.getFeatured());
        restored.setCategoryId(null); restored.setProvince(null); restored.setFeatured(false);
        assertNull(restored.getCategoryId()); assertNull(restored.getProvince()); assertNull(restored.getFeatured());
    }
    @Test public void removedSelectionsClearAfterSuccessfulCatalogResponse() {
        model.setCategoryId("removed"); model.setProvince("Removed");
        model.loadFilters();
        categories.categoryCallback.onSuccess(Collections.emptyList()); provinces.provinceCallback.onSuccess(Collections.emptyList());
        assertNull(model.getCategoryId()); assertNull(model.getProvince());
    }
    @Test public void invalidCategoriesAreIgnoredAndDuplicatesCollapsed() {
        model.loadFilters();
        categories.categoryCallback.onSuccess(Arrays.asList(null, category(null, "Invalid"), category("x", ""),
                category("nature", "Nature"), category("nature", "Thiên nhiên")));
        assertEquals(1, model.getCategoriesState().getValue().getData().size());
    }
    @Test public void clearingCancelsBothSourcesAndRejectsLateResults() {
        model.loadFilters();
        store.clear();
        assertTrue(categories.call.isCanceled()); assertTrue(provinces.call.isCanceled());
        categories.categoryCallback.onSuccess(Collections.emptyList()); provinces.provinceCallback.onError("Late");
        assertEquals(UiState.Status.LOADING, model.getCategoriesState().getValue().getStatus());
        assertEquals(UiState.Status.LOADING, model.getProvincesState().getValue().getStatus());
        model.loadFilters(); assertEquals(1, categories.count); assertEquals(1, provinces.count);
    }

    @Test public void draftDoesNotLoadUntilAppliedAndRetryUsesAppliedValues() {
        model.setCategoryId("nature"); model.setProvince("Huế"); model.setFeatured(true);
        assertEquals(0, places.calls.size());
        model.apply(); model.apply();
        assertEquals(1, places.calls.size());
        assertEquals("nature", places.calls.get(0).category);
        assertEquals("Huế", places.calls.get(0).province);
        assertEquals(Boolean.TRUE, places.calls.get(0).featured);
        model.setProvince("Đà Nẵng");
        places.callbacks.get(0).onError("Offline");
        model.retryResults();
        assertEquals("Huế", places.calls.get(1).province);
    }
    @Test public void resetClearsDraftAndAppliedAndEmptyResultIsCached() {
        model.setCategoryId("nature"); model.reset();
        assertNull(places.calls.get(0).category); assertNull(places.calls.get(0).featured);
        places.callbacks.get(0).onSuccess(Collections.emptyList(), null);
        assertEquals(UiState.Status.EMPTY, model.getPlacesState().getValue().getStatus());
        model.loadInitialResults(); assertEquals(1, places.calls.size());
    }
    @Test public void newHomeCategoryCancelsOldRequestAndIgnoresLateResponse() {
        model.loadInitialResults(); model.openCategory("beach");
        assertTrue(places.calls.get(0).isCanceled());
        places.callbacks.get(1).onSuccess(Collections.emptyList(), null);
        places.callbacks.get(0).onError("Late");
        assertEquals(UiState.Status.EMPTY, model.getPlacesState().getValue().getStatus());
        assertEquals("beach", places.calls.get(1).category);
    }

    @Test public void failedNextKeepsDisplayedPageAndRetryUsesRequestedPage() {
        model.apply();
        com.example.projectviettravel.data.remote.dto.Pagination metadata = new com.example.projectviettravel.data.remote.dto.Pagination();
        metadata.setPage(1); metadata.setTotalPages(3); metadata.setTotalItems(12); metadata.setHasNextPage(true);
        places.callbacks.get(0).onSuccess(Collections.singletonList(new com.example.projectviettravel.data.model.Place()), metadata);
        model.next(); model.next();
        assertEquals(2, places.calls.size());
        places.callbacks.get(1).onError("Offline");
        assertEquals(1, model.getDisplayedPage()); assertEquals(1, model.getPlacesState().getValue().getData().size());
        model.retryResults(); assertEquals(Integer.valueOf(2), places.calls.get(2).page);
        places.callbacks.get(2).onSuccess(Collections.emptyList(), metadata);
        assertEquals(2, model.getDisplayedPage());
        model.previous(); assertEquals(Integer.valueOf(1), places.calls.get(3).page);
    }
    @Test public void singlePageDisablesBothDirections() {
        model.apply();
        com.example.projectviettravel.data.remote.dto.Pagination metadata = new com.example.projectviettravel.data.remote.dto.Pagination();
        metadata.setTotalPages(1);
        places.callbacks.get(0).onSuccess(Collections.emptyList(), metadata);
        model.next(); model.previous(); assertEquals(1, places.calls.size());
        assertFalse(model.canNext()); assertFalse(model.canPrevious());
    }
    private static class Places extends PlaceRepository {
        final List<PendingCall> calls = new ArrayList<>();
        final List<PlacesCallback> callbacks = new ArrayList<>();
        Places() { super(null); }
        @Override public Call<com.example.projectviettravel.data.remote.dto.PaginatedResponse<com.example.projectviettravel.data.model.Place>>
            getPlaces(String category, String province, String search, Boolean featured, int page, int limit, PlacesCallback callback) {
            PendingCall call = new PendingCall(category,province,search,featured,page,limit);
            calls.add(call); callbacks.add(callback); return call;
        }
    }
    private static Category category(String id, String name) {
        Category result = new Category(); result.setId(id); result.setName(name); return result;
    }
    private static class Categories extends CategoryRepository {
        CategoryCallback categoryCallback; int count; PendingCall call;
        Categories() { super(null); }
        @Override public Call<ApiResponse<List<Category>>> getCategories(CategoryCallback callback) {
            this.categoryCallback = callback; count++; call = new PendingCall(null,null,null,null,1,4); return call;
        }
    }
    private static class Provinces extends ProvinceRepository {
        ProvinceCallback provinceCallback; int count; PendingCall call;
        Provinces() { super(null); }
        @Override public Call<ApiResponse<List<String>>> getProvinces(ProvinceCallback callback) {
            this.provinceCallback = callback; count++; call = new PendingCall(null,null,null,null,1,4); return call;
        }
    }
}
