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
    private HomeViewModel model;
    private final List<Section> sections = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ViewPager2 pager;
    private BannerPagerAdapter banners;
    private LinearLayout indicators;
    private int bannerPage;
    private boolean pagerIdle = true;
    private final Runnable advance = () -> {
        if (canAdvance()) pager.setCurrentItem((pager.getCurrentItem() + 1) % banners.getItemCount(), true);
    };
    private final ViewPager2.OnPageChangeCallback pageCallback = new ViewPager2.OnPageChangeCallback() {
        @Override public void onPageSelected(int position) { bannerPage = position; drawIndicators(); }
        @Override public void onPageScrollStateChanged(int state) {
            pagerIdle = state == ViewPager2.SCROLL_STATE_IDLE;
            scheduleBanner();
        }
    };
    public static HomeFragment newInstance() { return new HomeFragment(); }
    @Override public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup parent, Bundle state) {
        return inflater.inflate(R.layout.fragment_home, parent, false);
    }
    @Override public void onViewCreated(@NonNull View root, Bundle state) {
        super.onViewCreated(root, state);
        if (state != null) bannerPage = state.getInt("banner_page", 0);
        model = new ViewModelProvider(this, new HomeViewModel.Factory(
                new PlaceRepository(ApiClient.getService()), new CategoryRepository(ApiClient.getService())))
                .get(HomeViewModel.class);
        int[] ids = {R.id.sectionHomeNature, R.id.sectionHomeHistory, R.id.sectionHomeBeach};
        for (int i = 0; i < ids.length; i++) {
            Section section = new Section(root.findViewById(ids[i]), HomeViewModel.CATEGORY_IDS.get(i));
            sections.add(section);
            model.getCategoryUiState(section.id).observe(getViewLifecycleOwner(), section::render);
        }
        View catalogError = root.findViewById(R.id.homeErrorState);
        catalogError.findViewById(R.id.btnRetry).setOnClickListener(v -> model.retryCatalog());
        model.getCatalog().observe(getViewLifecycleOwner(), value -> {
            show(root.findViewById(R.id.progressHome), value.getStatus() == UiState.Status.LOADING);
            show(catalogError, value.getStatus() == UiState.Status.ERROR);
            show(root.findViewById(R.id.homeEmptyState), value.getStatus() == UiState.Status.EMPTY);
            if (value.getMessage() != null) ((TextView) catalogError.findViewById(R.id.txtErrorMessage)).setText(value.getMessage());
            Map<String, String> titles = value.getData();
            for (Section section : sections) {
                boolean available = titles != null && titles.containsKey(section.id);
                show(section.root, available);
                if (available) ((TextView) section.root.findViewById(R.id.txtCategoryName)).setText(titles.get(section.id));
            }
        });
        pager = root.findViewById(R.id.bannerViewPager);
        indicators = root.findViewById(R.id.bannerIndicator);
        banners = new BannerPagerAdapter(this::openPlace);
        pager.setAdapter(banners);
        pager.registerOnPageChangeCallback(pageCallback);
        View bannerError = root.findViewById(R.id.bannerErrorState);
        bannerError.findViewById(R.id.btnRetry).setOnClickListener(v -> model.retryBanner());
        model.getBanner().observe(getViewLifecycleOwner(), value -> {
            int wantedPage = bannerPage;
            banners.setData(value.getData());
            boolean hasData = banners.getItemCount() > 0;
            show(root.findViewById(R.id.bannerContainer), hasData || value.getStatus() == UiState.Status.LOADING);
            show(pager, hasData);
            show(root.findViewById(R.id.progressBanner), value.getStatus() == UiState.Status.LOADING);
            show(bannerError, value.getStatus() == UiState.Status.ERROR);
            if (value.getMessage() != null) ((TextView) bannerError.findViewById(R.id.txtErrorMessage)).setText(value.getMessage());
            bannerPage = hasData ? Math.min(wantedPage, banners.getItemCount() - 1) : wantedPage;
            if (hasData) pager.setCurrentItem(bannerPage, false);
            drawIndicators();
            scheduleBanner();
        });
        root.findViewById(R.id.btnOpenSearch).setOnClickListener(v -> startActivity(new Intent(requireContext(), SearchActivity.class)));
        model.loadHome();
    }
    private void openPlace(Place place) {
        if (place.getId() != null && !place.getId().trim().isEmpty())
            startActivity(new Intent(requireContext(), PlaceDetailActivity.class).putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.getId()));
    }
    private static void show(View view, boolean visible) { view.setVisibility(visible ? View.VISIBLE : View.GONE); }
    private boolean canAdvance() {
        return isResumed() && !isHidden() && pagerIdle && pager != null && banners != null && banners.getItemCount() > 1;
    }
    private void scheduleBanner() {
        handler.removeCallbacks(advance);
        if (canAdvance()) handler.postDelayed(advance, 3000);
    }
    private void drawIndicators() {
        if (indicators == null || banners == null) return;
        if (indicators.getChildCount() != banners.getItemCount()) {
            indicators.removeAllViews();
            for (int i = 0; i < banners.getItemCount(); i++) {
                indicators.addView(new View(requireContext()));
            }
        }
        show(indicators, banners.getItemCount() > 0);
        for (int i = 0; i < banners.getItemCount(); i++) {
            View dot = indicators.getChildAt(i);
            int width = getResources().getDimensionPixelSize(i == bannerPage ? R.dimen.indicator_active_width : R.dimen.indicator_size);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, getResources().getDimensionPixelSize(R.dimen.indicator_size));
            params.setMarginStart(getResources().getDimensionPixelSize(R.dimen.spacing_xs));
            dot.setBackgroundResource(i == bannerPage ? R.drawable.bg_indicator_active : R.drawable.bg_indicator_inactive);
            dot.setLayoutParams(params);
        }
    }
    @Override public void onResume() { super.onResume(); scheduleBanner(); }
    @Override public void onPause() { handler.removeCallbacks(advance); super.onPause(); }
    @Override public void onHiddenChanged(boolean hidden) { super.onHiddenChanged(hidden); scheduleBanner(); }
    @Override public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("banner_page", bannerPage);
    }
    @Override public void onDestroyView() {
        handler.removeCallbacks(advance);
        pager.unregisterOnPageChangeCallback(pageCallback);
        pager.setAdapter(null);
        banners.cancelPendingImages();
        for (Section section : sections) section.dispose();
        sections.clear();
        pager = null; banners = null; indicators = null; pagerIdle = true;
        super.onDestroyView();
    }
    private final class Section {
        final View root, content, loading, empty, error;
        final GridView grid;
        final PlaceGridAdapter adapter;
        final String id;
        List<Place> rendered;
        final Runnable resize = this::resize;
        final View.OnLayoutChangeListener layout = (v,l,t,r,b,ol,ot,or,ob) -> v.post(resize);
        Section(View root, String id) {
            this.root = root; this.id = id;
            grid = root.findViewById(R.id.gridCategoryPlaces);
            content = root.findViewById(R.id.categoryContentContainer);
            loading = root.findViewById(R.id.progressCategory);
            empty = root.findViewById(R.id.categoryEmptyState);
            error = root.findViewById(R.id.categoryErrorState);
            ((TextView) empty.findViewById(R.id.txtEmptyTitle)).setText(R.string.home_category_empty_title);
            ((TextView) empty.findViewById(R.id.txtEmptyMessage)).setText(R.string.home_category_empty_message);
            adapter = new PlaceGridAdapter(requireContext());
            adapter.setOnPlaceClickListener(HomeFragment.this::openPlace);
            grid.setAdapter(adapter);
            grid.addOnLayoutChangeListener(layout);
            error.findViewById(R.id.btnRetry).setOnClickListener(v -> model.retryCategory(id));
            root.findViewById(R.id.btnViewMore).setOnClickListener(v -> ((MainActivity) requireActivity()).openExplore(id));
        }
        void render(UiState<List<Place>> state) {
            boolean data = state.getData() != null && !state.getData().isEmpty();
            boolean busy = state.getStatus() == UiState.Status.LOADING;
            boolean isEmpty = state.getStatus() == UiState.Status.EMPTY;
            if (rendered != state.getData()) {
                rendered = state.getData();
                adapter.setData(rendered);
                ViewGroup.LayoutParams params = grid.getLayoutParams();
                params.height = getResources().getDimensionPixelSize(R.dimen.home_grid_height);
                grid.setLayoutParams(params);
                grid.setSelection(0);
            }
            show(content, data || busy || isEmpty);
            show(grid, data); show(loading, busy); show(empty, isEmpty && !data);
            show(error, state.getStatus() == UiState.Status.ERROR);
            error.findViewById(R.id.btnRetry).setEnabled(!busy);
            if (state.getMessage() != null) ((TextView) error.findViewById(R.id.txtErrorMessage)).setText(state.getMessage());
        }
        void resize() {
            if (adapter.getCount() == 0 || grid.getFirstVisiblePosition() != 0 || grid.getChildCount() < adapter.getCount()) return;
            int bottom = 0;
            for (int i = 0; i < adapter.getCount(); i++) bottom = Math.max(bottom, grid.getChildAt(i).getBottom());
            int height = bottom + grid.getPaddingBottom();
            ViewGroup.LayoutParams params = grid.getLayoutParams();
            if (height > 0 && params.height != height) { params.height = height; grid.setLayoutParams(params); }
        }
        void dispose() {
            grid.removeOnLayoutChangeListener(layout);
            grid.removeCallbacks(resize);
            grid.setAdapter(null);
            adapter.cancelPendingImages();
            adapter.setOnPlaceClickListener(null);
        }
    }
}
