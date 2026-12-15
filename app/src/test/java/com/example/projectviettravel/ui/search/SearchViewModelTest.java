package com.example.projectviettravel.ui.search;
import androidx.arch.core.executor.*;
import androidx.lifecycle.*;
import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.dto.*;
import com.example.projectviettravel.data.repository.PlaceRepository;
import com.example.projectviettravel.support.ControllablePlacesService.PendingCall;
import com.example.projectviettravel.utils.UiState;
import java.util.*;
import org.junit.*;
import retrofit2.Call;
import static org.junit.Assert.*;

public class SearchViewModelTest {
    Fake repository; Clock clock; SearchViewModel model; ViewModelStore store;
    @Before public void setup() {
        ArchTaskExecutor.getInstance().setDelegate(new TaskExecutor() {
            public void executeOnDiskIO(Runnable r) { r.run(); }
            public void postToMainThread(Runnable r) { r.run(); }
            public boolean isMainThread() { return true; }
        });
        repository = new Fake(); clock = new Clock();
        model = new SearchViewModel(new SavedStateHandle(), repository, clock);
        store = new ViewModelStore(); store.put("search", model);
    }
    @After public void cleanup() { store.clear(); ArchTaskExecutor.getInstance().setDelegate(null); }
    @Test public void debounceCoalescesTypingAndBlankDoesNotRequest() {
        model.queryChanged("h"); model.queryChanged("ha"); model.queryChanged("ha long");
        assertTrue(repository.calls.isEmpty()); clock.fire();
        assertEquals(1, repository.calls.size()); assertEquals("ha long", repository.calls.get(0).search);
        assertEquals(Integer.valueOf(50), repository.calls.get(0).limit);
        model.queryChanged(" "); assertTrue(repository.calls.get(0).isCanceled());
        assertEquals(UiState.Status.IDLE, model.getState().getValue().getStatus());
    }
    @Test public void newerQueryRejectsOldResponseEvenDuringDebounce() {
        model.queryChanged("ha"); clock.fire();
        model.queryChanged("hue");
        repository.callbacks.get(0).onSuccess(rows(0,1), page(1,1));
        assertEquals(UiState.Status.LOADING, model.getState().getValue().getStatus());
        assertNull(model.getState().getValue().getData());
        clock.fire();
        repository.callbacks.get(1).onSuccess(Collections.emptyList(), page(1,1));
        repository.callbacks.get(0).onError("late");
        assertEquals(UiState.Status.EMPTY, model.getState().getValue().getStatus());
    }
    @Test public void fetchesBeyondFiftyAndRetriesOnlyFailedPage() {
        model.queryChanged("vietnam"); clock.fire();
        repository.callbacks.get(0).onSuccess(rows(0,50), page(1,2));
        assertEquals(2, repository.calls.size());
        repository.callbacks.get(1).onError("Offline");
        assertEquals(50, model.getState().getValue().getData().size());
        model.retry(); assertEquals(Integer.valueOf(2), repository.calls.get(2).page);
        repository.callbacks.get(2).onSuccess(rows(50,5), page(2,2));
        assertEquals(55, model.getState().getValue().getData().size());
        assertEquals(UiState.Status.SUCCESS, model.getState().getValue().getStatus());
    }
    @Test public void clearAndCloseCancelPendingWork() {
        model.queryChanged("ha"); model.queryChanged(""); assertNull(clock.pending);
        model.queryChanged("hue"); store.clear(); assertNull(clock.pending);
        assertTrue(repository.calls.isEmpty());
    }
    private static List<Place> rows(int offset, int count) {
        List<Place> rows = new ArrayList<>();
        for (int i=0; i<count; i++) { Place p = new Place(); p.setId("place_"+(offset+i)); rows.add(p); }
        return rows;
    }
    private static Pagination page(int number, int total) {
        Pagination p = new Pagination(); p.setPage(number); p.setTotalPages(total); p.setHasNextPage(number<total); return p;
    }
    static class Clock implements SearchViewModel.Scheduler {
        Runnable pending;
        public void post(Runnable r) { pending=r; }
        public void cancel(Runnable r) { if (pending==r) pending=null; }
        void fire() { Runnable r=pending; pending=null; r.run(); }
    }
    static class Fake extends PlaceRepository {
        List<PendingCall> calls=new ArrayList<>(); List<PlacesCallback> callbacks=new ArrayList<>();
        Fake() { super(null); }
        @Override public Call<PaginatedResponse<Place>> getPlaces(String c,String p,String s,Boolean f,int page,int limit,PlacesCallback callback) {
            PendingCall call=new PendingCall(c,p,s,f,page,limit); calls.add(call); callbacks.add(callback); return call;
        }
    }
}
