package com.example.projectviettravel.ui.detail;
import androidx.arch.core.executor.*;
import androidx.lifecycle.*;

import com.example.projectviettravel.data.remote.dto.ApiResponse;
import com.example.projectviettravel.data.repository.PlaceRepository;
import com.example.projectviettravel.data.model.PlaceDetail;
import com.example.projectviettravel.support.ControllablePlacesService.PendingCall;
import com.example.projectviettravel.utils.UiState;
import org.junit.*;
import retrofit2.Call;
import static org.junit.Assert.*;

public class PlaceDetailViewModelTest {
    Fake repository; PlaceDetailViewModel model; ViewModelStore store;
    @Before public void setup() {
        ArchTaskExecutor.getInstance().setDelegate(new TaskExecutor() {
            public void executeOnDiskIO(Runnable r) { r.run(); }
            public void postToMainThread(Runnable r) { r.run(); }
            public boolean isMainThread() { return true; }
        });
        repository = new Fake(); model = new PlaceDetailViewModel(repository);
        store = new ViewModelStore(); store.put("detail", model);
    }
    @After public void cleanup() { store.clear(); ArchTaskExecutor.getInstance().setDelegate(null); }
    @Test public void invalidIdDoesNotRequest() {
        model.load(" "); assertEquals(0, repository.count);
        assertEquals(UiState.Status.ERROR, model.getPlaceDetailState().getValue().getStatus());
    }
    @Test public void retryUsesSameIdAndDuplicateLoadsAreIgnored() {
        model.load("place_001"); model.load("place_001");
        repository.callback.onError("404");
        model.retry(); model.retry();
        assertEquals(2, repository.count); assertEquals("place_001", repository.id);
    }
    @Test public void nullableDetailIsCachedAndLateCallbacksAreIgnored() {
        model.load("place_001"); PlaceDetail detail = new PlaceDetail();
        repository.callback.onSuccess(detail); model.load("place_001");
        assertSame(detail, model.getPlaceDetailState().getValue().getData());
        assertEquals(1, repository.count);
        store.clear(); assertTrue(repository.call.isCanceled());
        repository.callback.onError("Late"); assertSame(detail, model.getPlaceDetailState().getValue().getData());
    }
    static class Fake extends PlaceRepository {
        PlaceDetailCallback callback; PendingCall call; int count; String id;
        Fake() { super(null); }
        @Override public Call<ApiResponse<PlaceDetail>> getPlaceDetail(String id, PlaceDetailCallback callback) {
            this.id=id; this.callback=callback; count++;
            call = new PendingCall(null,null,null,null,1,4); return call;
        }
    }
}
