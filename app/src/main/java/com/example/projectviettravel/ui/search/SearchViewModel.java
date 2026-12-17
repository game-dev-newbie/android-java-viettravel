package com.example.projectviettravel.ui.search;
import android.os.*;
import androidx.lifecycle.*;
import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.ApiClient;
import com.example.projectviettravel.data.remote.dto.Pagination;
import com.example.projectviettravel.data.repository.PlaceRepository;
import com.example.projectviettravel.utils.UiState;
import java.util.*;
import retrofit2.Call;

public class SearchViewModel extends ViewModel {
    public interface Scheduler {
        /**
         * Quy định cách lên lịch một tác vụ tìm kiếm sau khoảng chờ debounce.
         */
        void post(Runnable runnable);
        /**
         * Quy định cách hủy một tác vụ tìm kiếm đã lên lịch.
         */
        void cancel(Runnable runnable);
    }
    private static class Debouncer implements Scheduler {
        private final Handler handler = new Handler(Looper.getMainLooper());
        /**
         * Lên lịch thực hiện tìm kiếm sau 400 mili giây trên luồng chính.
         */
        public void post(Runnable r) {
            handler.postDelayed(r, 400);
        }
        /**
         * Hủy tác vụ tìm kiếm đang chờ trong bộ lập lịch.
         */
        public void cancel(Runnable r) {
            handler.removeCallbacks(r);
        }
    }
    private final SavedStateHandle saved;
    private final PlaceRepository repository;
    private final Scheduler scheduler;
    private final MutableLiveData<UiState<List<Place>>> state = new MutableLiveData<>(UiState.idle());
    private final LinkedHashMap<String, Place> collected = new LinkedHashMap<>();
    private Runnable pending;
    private Call<?> request;
    private int generation, requestSerial, requestedPage = 1;
    private boolean cleared;
    /**
     * Khởi tạo trạng thái lưu từ khóa, repository tìm địa điểm và bộ lập lịch debounce.
     */
    public SearchViewModel(SavedStateHandle saved) { this(saved, new PlaceRepository(ApiClient.getService()), new Debouncer()); }
    /**
     * Khởi tạo trạng thái lưu từ khóa, repository tìm địa điểm và bộ lập lịch debounce.
     */
    public SearchViewModel(SavedStateHandle saved, PlaceRepository repository, Scheduler scheduler) {
        this.saved = saved;
        this.repository = repository;
        this.scheduler = scheduler;
    }
    /**
     * Cung cấp LiveData chứa trạng thái và danh sách kết quả tìm kiếm.
     */
    public LiveData<UiState<List<Place>>> getState() { return state; }
    /**
     * Trả về từ khóa đã lưu, hoặc chuỗi rỗng nếu người dùng chưa nhập.
     */
    public String getQuery() {
        String q = saved.get("query");
        return q == null ? "" : q;
    }
    /**
     * Tìm lại từ khóa đã lưu khi ViewModel chưa bắt đầu tải kết quả.
     */
    public void restore() {
        if (state.getValue().getStatus() == UiState.Status.IDLE && !getQuery().trim().isEmpty())
            begin(getQuery());
    }
    /**
     * Lưu từ khóa mới và bắt đầu debounce nếu nội dung sau khi bỏ khoảng trắng hai đầu đã thay đổi.
     */
    public void queryChanged(String query) {
        String old = getQuery(); saved.set("query", query);
        if (!old.trim().equals(query.trim())) begin(query);
    }
    /**
     * Hủy lịch chờ và yêu cầu cũ, xóa kết quả rồi lên lịch tìm kiếm; từ khóa rỗng đưa giao diện về trạng thái ban đầu.
     */
    private void begin(String query) {
        if (cleared) return;
        int version = ++generation;
        if (pending != null) scheduler.cancel(pending);
        if (request != null) request.cancel();
        collected.clear(); requestedPage = 1;
        if (query.trim().isEmpty()) { state.setValue(UiState.idle()); return; }
        state.setValue(UiState.loading(null));
        pending = () -> { pending = null; fetch(query.trim(), 1, version); };
        scheduler.post(pending);
    }
    /**
     * Tải lại trang bị lỗi và giữ các kết quả đã nhận trước đó.
     */
    public void retry() {
        if (state.getValue().getStatus() != UiState.Status.ERROR || cleared) return;
        state.setValue(UiState.loading(new ArrayList<>(collected.values())));
        fetch(getQuery().trim(), requestedPage, ++generation);
    }
    /**
     * Tải từng trang 50 địa điểm, gộp kết quả theo mã và tự tải trang tiếp theo; bỏ qua phản hồi của từ khóa cũ.
     */
    private void fetch(String query, int page, int version) {
        if (cleared || version != generation) return;
        requestedPage = page;
        int serial = ++requestSerial;
        Call<?> call = repository.getPlaces(
                null,
                null,
                query,
                null,
                page,
                50,
                new PlaceRepository.PlacesCallback() {
            /**
             * Kiểm tra phân trang, gộp địa điểm theo mã và tự tải trang kế tiếp; chỉ cập nhật kết quả của lượt tìm hiện tại.
             */
            @Override public void onSuccess(List<Place> rows, Pagination pagination) {
                if (cleared || version != generation) return;
                if (pagination == null || pagination.getPage() != page) {
                    onError("Thông tin phân trang không hợp lệ. Vui lòng thử lại.");
                    return;
                }
                int previousSize = collected.size();
                for (Place place : rows) {
                    if (place.getId() != null) {
                        collected.put(place.getId(), place);
                    }
                }
                boolean more = pagination.isHasNextPage();
                if (more && (pagination.getTotalPages() <= page || collected.size() == previousSize)) {
                    onError("Không thể tải phần kết quả tiếp theo. Vui lòng thử lại."); return;
                }
                List<Place> result = Collections.unmodifiableList(new ArrayList<>(collected.values()));
                if (more) {
                    state.setValue(UiState.loading(result));
                    fetch(query, page + 1, version);
                } else state.setValue(result.isEmpty() ? UiState.empty(result) : UiState.success(result));
            }
            /**
             * Hiển thị lỗi của lượt tìm hiện tại và giữ những địa điểm đã tải được.
             */
            @Override
            public void onError(String message) {
                if (!cleared && version == generation) {
                    state.setValue(UiState.error(new ArrayList<>(collected.values()), message));
                }
            }
        });
        if (cleared
                || version != generation
                || serial != requestSerial) {
            call.cancel();
        } else request = call;
    }
    /**
     * Đánh dấu ViewModel đã kết thúc, hủy lịch debounce và yêu cầu tìm kiếm đang chạy.
     */
    @Override protected void onCleared() {
        cleared = true;
        if (pending != null) scheduler.cancel(pending);
        if (request != null) request.cancel();
    }
}
