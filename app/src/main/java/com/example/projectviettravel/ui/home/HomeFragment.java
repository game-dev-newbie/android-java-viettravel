package com.example.projectviettravel.ui.home;

import android.content.Intent;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import com.example.projectviettravel.R;
import com.example.projectviettravel.adapter.*;
import com.example.projectviettravel.data.model.Place;
import com.example.projectviettravel.data.remote.ApiClient;
import com.example.projectviettravel.data.repository.*;
import com.example.projectviettravel.ui.main.MainActivity;
import com.example.projectviettravel.ui.search.SearchActivity;
import com.example.projectviettravel.ui.detail.PlaceDetailActivity;
import com.example.projectviettravel.utils.UiState;
import java.util.*;

public class HomeFragment extends Fragment {
    private HomeViewModel viewModel;
    private final List<Section> sections = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ViewPager2 pager;
    private BannerPagerAdapter bannerPagerAdapter;
    private LinearLayout indicators;
    private int bannerPage;
    private boolean pagerIdle = true;
    private final Runnable advance = () -> {
        if (canAdvance()) {
            pager.setCurrentItem(
                    (pager.getCurrentItem() + 1) % bannerPagerAdapter.getItemCount(),
                    true);
        }
    };
    private final ViewPager2.OnPageChangeCallback pageCallback = new ViewPager2.OnPageChangeCallback() {
        /**
         * Ghi nhớ banner đang chọn và cập nhật các chấm chỉ vị trí.
         */
        @Override
        public void onPageSelected(int position) {
            bannerPage = position;
            drawIndicators();
        }

        /**
         * Ghi nhận banner đã dừng hay đang cuộn để điều chỉnh lịch tự chuyển.
         */
        @Override
        public void onPageScrollStateChanged(int state) {
            pagerIdle = state == ViewPager2.SCROLL_STATE_IDLE;
            scheduleBanner();
        }
    };
    /**
     * Tạo một Fragment mới để hiển thị trang chủ.
     */
    public static HomeFragment newInstance() { return new HomeFragment(); }
    /**
     * Tạo cây giao diện trang chủ từ file XML.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup parent, Bundle state) {
        return inflater.inflate(R.layout.fragment_home, parent, false);
    }

    // Khởi tạo giao diện home fragment
    /**
     * Kết nối ViewModel, ba nhóm địa điểm và banner; đăng ký quan sát dữ liệu và các thao tác tìm kiếm, thử lại.
     */
    @Override
    public void onViewCreated(@NonNull View root, Bundle state) {
        super.onViewCreated(root, state);
        if (state != null) bannerPage = state.getInt("banner_page", 0);

        viewModel = new ViewModelProvider(this, new HomeViewModel.Factory(
                new PlaceRepository(ApiClient.getService()),
                new CategoryRepository(ApiClient.getService())))
                .get(HomeViewModel.class);

        // Tạo view các category section
        int[] ids = {R.id.sectionHomeNature, R.id.sectionHomeHistory, R.id.sectionHomeBeach};
        for (int i = 0; i < ids.length; i++) {
            Section section = new Section(root.findViewById(ids[i]), HomeViewModel.CATEGORY_IDS.get(i));
            sections.add(section);
            viewModel.getCategoryPlacesUiState(section.id)
                    .observe(getViewLifecycleOwner(), section::render);
        }

        View catalogError = root.findViewById(R.id.homeErrorState);
        catalogError.findViewById(R.id.btnRetry).setOnClickListener(v -> viewModel.retryCatalog());
        viewModel.getCatalog().observe(getViewLifecycleOwner(),
                value -> {
            show(root.findViewById(R.id.progressHome), value.getStatus() == UiState.Status.LOADING);
            show(catalogError, value.getStatus() == UiState.Status.ERROR);
            show(root.findViewById(R.id.homeEmptyState), value.getStatus() == UiState.Status.EMPTY);

            if (value.getMessage() != null) {
                ((TextView) catalogError.findViewById(R.id.txtErrorMessage)).setText(value.getMessage());
            }
            Map<String, String> titles = value.getData();

            for (Section section : sections) {
                boolean available = titles != null && titles.containsKey(section.id);
                show(section.root, available);
                if (available) {
                    ((TextView) section.root.findViewById(R.id.txtCategoryName)).setText(titles.get(section.id));
                }
            }
        });
        // Tạo view banner
        pager = root.findViewById(R.id.bannerViewPager);
        indicators = root.findViewById(R.id.bannerIndicator);
        bannerPagerAdapter = new BannerPagerAdapter(place -> openPlace(place));
        pager.setAdapter(bannerPagerAdapter);
        pager.registerOnPageChangeCallback(pageCallback);
        View bannerError = root.findViewById(R.id.bannerErrorState);
        bannerError.findViewById(R.id.btnRetry).setOnClickListener(v -> viewModel.retryBanner());

        viewModel.getBanner().observe(getViewLifecycleOwner(),
                value -> {
            int wantedPage = bannerPage;
            bannerPagerAdapter.setData(value.getData());
            boolean hasData = bannerPagerAdapter.getItemCount() > 0;
            show(root.findViewById(R.id.bannerContainer), hasData || value.getStatus() == UiState.Status.LOADING);
            show(pager, hasData);
            show(root.findViewById(R.id.progressBanner), value.getStatus() == UiState.Status.LOADING);
            show(bannerError, value.getStatus() == UiState.Status.ERROR);
            if (value.getMessage() != null) {
                ((TextView) bannerError.findViewById(R.id.txtErrorMessage)).setText(value.getMessage());
            }
            bannerPage = hasData
                    ? Math.min(wantedPage, bannerPagerAdapter.getItemCount() - 1)
                    : wantedPage;
            if (hasData) pager.setCurrentItem(bannerPage, false);
            drawIndicators();
            scheduleBanner();
        });
        root.findViewById(R.id.btnOpenSearch).setOnClickListener(v -> startActivity(new Intent(requireContext(), SearchActivity.class)));
        viewModel.loadHome();
    }

    // Chuyển place_id bằng intent cho place detail activity
    /**
     * Mở màn hình chi tiết và truyền mã của địa điểm được chọn nếu mã hợp lệ.
     */
    private void openPlace(Place place) {
        if (place.getId() != null && !place.getId().trim().isEmpty()) {
            Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
            intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.getId());
            startActivity(intent);
        }
    }

    // Show giao diện dựa trên state cung cấp
    /**
     * Hiển thị hoặc ẩn hẳn một thành phần giao diện theo điều kiện truyền vào.
     */
    private static void show(View view, boolean visible) {
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
    // Kiểm tra trạng thái của view banner
    /**
     * Kiểm tra trang chủ đang hoạt động, không bị ẩn, banner đã dừng cuộn và có nhiều hơn một mục để tự chuyển.
     */
    private boolean canAdvance() {
        return isResumed()
                && !isHidden()
                && pagerIdle
                && pager != null
                && bannerPagerAdapter != null
                && bannerPagerAdapter.getItemCount() > 1;
    }

    // Kiểm soát animation trượt của banner
    /**
     * Hủy lịch chuyển cũ và hẹn chuyển banner sau 3 giây nếu đủ điều kiện.
     */
    private void scheduleBanner() {
        handler.removeCallbacks(advance);
        if (canAdvance()) {
            handler.postDelayed(advance, 3000);
        }
    }

    // Vẽ view chấm động ở banner
    /**
     * Tạo và cập nhật các chấm chỉ vị trí, làm nổi bật chấm ứng với banner hiện tại.
     */
    private void drawIndicators() {
        if (indicators == null || bannerPagerAdapter == null) return;

        if (indicators.getChildCount() != bannerPagerAdapter.getItemCount()) {
            indicators.removeAllViews();
            for (int i = 0; i < bannerPagerAdapter.getItemCount(); i++) {
                indicators.addView(new View(requireContext()));
            }
        }
        show(indicators, bannerPagerAdapter.getItemCount() > 0);
        for (int i = 0; i < bannerPagerAdapter.getItemCount(); i++) {
            View dot = indicators.getChildAt(i);
            int width = getResources().getDimensionPixelSize(i == bannerPage ? R.dimen.indicator_active_width : R.dimen.indicator_size);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, getResources().getDimensionPixelSize(R.dimen.indicator_size));
            params.setMarginStart(getResources().getDimensionPixelSize(R.dimen.spacing_xs));
            dot.setBackgroundResource(i == bannerPage ? R.drawable.bg_indicator_active : R.drawable.bg_indicator_inactive);
            dot.setLayoutParams(params);
        }
    }
    /**
     * Lập lại lịch tự chuyển banner khi trang chủ trở lại trạng thái hoạt động.
     */
    @Override
    public void onResume() { super.onResume(); scheduleBanner(); }

    /**
     * Dừng tác vụ tự chuyển banner khi trang chủ tạm ngừng hoạt động.
     */
    @Override
    public void onPause() { handler.removeCallbacks(advance); super.onPause(); }

    /**
     * Cập nhật lịch chuyển banner khi trang chủ được hiện hoặc bị ẩn do chuyển tab.
     */
    @Override
    public void onHiddenChanged(boolean hidden) { super.onHiddenChanged(hidden); scheduleBanner(); }

    /**
     * Lưu vị trí banner để khôi phục khi giao diện được tạo lại.
     */
    @Override
    public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("banner_page", bannerPage);
    }
    /**
     * Dừng lịch banner, gỡ callback và adapter, hủy tải ảnh rồi giải phóng các tham chiếu giao diện.
     */
    @Override public void onDestroyView() {
        handler.removeCallbacks(advance);
        pager.unregisterOnPageChangeCallback(pageCallback);
        pager.setAdapter(null);
        bannerPagerAdapter.cancelPendingImages();
        for (Section section : sections) section.dispose();
        sections.clear();
        pager = null;
        bannerPagerAdapter = null;
        indicators = null;
        pagerIdle = true;
        super.onDestroyView();
    }

    // Đối tượng category section ở trong home fragment
    private final class Section {
        final View root, content, loading, empty, error;
        final GridView grid;
        final PlaceGridAdapter placeGridAdapter;
        final String id;
        List<Place> placeList;
        final Runnable resize = () -> resize();
        final View.OnLayoutChangeListener layout = (v,l,t,r,b,ol,ot,or,ob) -> v.post(resize);
        /**
         * Liên kết các view của một nhóm địa điểm và đăng ký thao tác mở chi tiết, thử lại, xem thêm.
         */
        Section(View root, String id) {
            this.root = root;
            this.id = id;

            grid = root.findViewById(R.id.gridCategoryPlaces);
            content = root.findViewById(R.id.categoryContentContainer);
            loading = root.findViewById(R.id.progressCategory);
            empty = root.findViewById(R.id.categoryEmptyState);
            error = root.findViewById(R.id.categoryErrorState);
            ((TextView) empty.findViewById(R.id.txtEmptyTitle)).setText(R.string.home_category_empty_title);
            ((TextView) empty.findViewById(R.id.txtEmptyMessage)).setText(R.string.home_category_empty_message);

            placeGridAdapter = new PlaceGridAdapter(requireContext());
            // Chạy sự kiện click vào một thẻ place
            placeGridAdapter.setOnPlaceClickListener(place -> openPlace(place));
            grid.setAdapter(placeGridAdapter);
            // Lắng nghe sự kiện giao diện thay đổi
            grid.addOnLayoutChangeListener(layout);

            // Sự kiện cho nút thử lại và nút xem thêm trong home fragment
            error.findViewById(R.id.btnRetry).setOnClickListener(v -> viewModel.retryCategory(id));
            root.findViewById(R.id.btnViewMore).setOnClickListener(v -> ((MainActivity) requireActivity()).openExplore(id));
        }
        /**
         * Cập nhật lưới địa điểm và các trạng thái đang tải, rỗng, lỗi của nhóm theo dữ liệu mới.
         */
        void render(UiState<List<Place>> state) {
            boolean data = state.getData() != null && !state.getData().isEmpty();
            boolean busy = state.getStatus() == UiState.Status.LOADING;
            boolean isEmpty = state.getStatus() == UiState.Status.EMPTY;
            if (placeList != state.getData()) {
                placeList = state.getData();
                placeGridAdapter.setData(placeList);
                ViewGroup.LayoutParams params = grid.getLayoutParams();
                params.height = getResources().getDimensionPixelSize(R.dimen.home_grid_height);
                grid.setLayoutParams(params);
                grid.setSelection(0);
            }
            show(content, data || busy || isEmpty);
            show(grid, data);
            show(loading, busy);
            show(empty, isEmpty && !data);
            show(error, state.getStatus() == UiState.Status.ERROR);

            error.findViewById(R.id.btnRetry).setEnabled(!busy);
            if (state.getMessage() != null) {
                ((TextView) error.findViewById(R.id.txtErrorMessage)).setText(state.getMessage());
            }
        }
        /**
         * Tính chiều cao lưới theo mép dưới các thẻ đã hiển thị để tránh thừa hoặc thiếu khoảng trống.
         */
        void resize() {
            if (placeGridAdapter.getCount() == 0
                    || grid.getFirstVisiblePosition() != 0
                    || grid.getChildCount() < placeGridAdapter.getCount()) return;

            int bottom = 0;
            for (int i = 0; i < placeGridAdapter.getCount(); i++)
                bottom = Math.max(bottom, grid.getChildAt(i).getBottom());

            int height = bottom + grid.getPaddingBottom();
            ViewGroup.LayoutParams params = grid.getLayoutParams();
            if (height > 0 && params.height != height) {
                params.height = height;
                grid.setLayoutParams(params);
            }
        }
        /**
         * Gỡ lắng nghe thay đổi bố cục, hủy tác vụ đo lại và tải ảnh, đồng thời tách adapter của nhóm.
         */
        void dispose() {
            grid.removeOnLayoutChangeListener(layout);
            grid.removeCallbacks(resize);
            grid.setAdapter(null);
            placeGridAdapter.cancelPendingImages();
            placeGridAdapter.setOnPlaceClickListener(null);
        }
    }
}
