package com.example.projectviettravel.ui.explore;

import android.os.Bundle;
import android.content.Intent;
import com.example.projectviettravel.adapter.PlaceGridAdapter;
import com.example.projectviettravel.ui.detail.PlaceDetailActivity;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.projectviettravel.R;
import com.example.projectviettravel.data.model.Category;
import com.example.projectviettravel.data.remote.ApiClient;
import com.example.projectviettravel.data.repository.*;
import com.example.projectviettravel.utils.UiState;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.*;

public class ExploreFragment extends Fragment {
    private ExploreViewModel exploreViewModel;
    private PlaceGridAdapter placeAdapter;
    private GridView grid;
    private Spinner categorySpinner, provinceSpinner;
    private final List<String> categoryIds = new ArrayList<>(), provinceValues = new ArrayList<>();

    /**
     * Tạo một Fragment mới để hiển thị màn hình khám phá.
     */
    public static ExploreFragment newInstance() { return new ExploreFragment(); }
    /**
     * Tạo cây giao diện khám phá từ file XML.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_explore, container, false);
    }
    /**
     * Kết nối bộ lọc, lưới kết quả và nút phân trang với ViewModel; nhận danh mục được mở từ trang chủ.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        exploreViewModel = new ViewModelProvider(this, new ExploreViewModel.Factory(this,
                new CategoryRepository(ApiClient.getService()),
                new ProvinceRepository(ApiClient.getService())))
                .get(ExploreViewModel.class);
        categorySpinner = view.findViewById(R.id.spinnerCategory);
        provinceSpinner = view.findViewById(R.id.spinnerProvince);

        categorySpinner.setSaveEnabled(false);
        provinceSpinner.setSaveEnabled(false);

        SwitchMaterial featured = view.findViewById(R.id.switchFeatured);
        featured.setSaveEnabled(false);
        featured.setChecked(Boolean.TRUE.equals(exploreViewModel.getFeatured()));
        featured.setOnCheckedChangeListener((button, checked) -> exploreViewModel.setFeatured(checked));

        view.findViewById(R.id.btnRetryCategories).setOnClickListener(v -> exploreViewModel.retryCategories());
        view.findViewById(R.id.btnRetryProvinces).setOnClickListener(v -> exploreViewModel.retryProvinces());

        exploreViewModel.getCategoriesState().observe(getViewLifecycleOwner(),
                value -> {
            List<String> labels = new ArrayList<>();
            categoryIds.clear();
            labels.add(getString(R.string.filter_all_categories)); categoryIds.add(null);
            if (value.getData() != null) {
                for (Category c : value.getData()) {
                    labels.add(c.getName());
                    categoryIds.add(c.getId());
                }
            }
            bindSpinner(categorySpinner, labels, categoryIds, true);
            renderSource(view,
                    value,
                    R.id.progressCategoryFilter,
                    R.id.txtCategoryFilterStatus,
                    R.id.btnRetryCategories,
                    categorySpinner);
        });
        exploreViewModel.getProvincesState().observe(getViewLifecycleOwner(),
                value -> {
            List<String> labels = new ArrayList<>();
            provinceValues.clear();
            labels.add(getString(R.string.filter_all_provinces));
            provinceValues.add(null);
            if (value.getData() != null) {
                labels.addAll(value.getData());
                provinceValues.addAll(value.getData());
            }
            bindSpinner(provinceSpinner, labels, provinceValues, false);
            renderSource(view,
                    value, R.id.progressProvinceFilter,
                    R.id.txtProvinceFilterStatus,
                    R.id.btnRetryProvinces, provinceSpinner);
        });
        exploreViewModel.getCategorySelection().observe(getViewLifecycleOwner(),
                selected ->
                categorySpinner.setSelection(Math.max(0, categoryIds.indexOf(selected))));

        exploreViewModel.getProvinceSelection().observe(getViewLifecycleOwner(),
                selected ->
                provinceSpinner.setSelection(Math.max(0, provinceValues.indexOf(selected))));

        getParentFragmentManager().setFragmentResultListener("explore_category", getViewLifecycleOwner(),
                (key, result) -> {
            exploreViewModel.openCategory(result.getString("category_id"));
            featured.setChecked(false);
        });

        grid = view.findViewById(R.id.gridExplorePlaces);
        placeAdapter = new PlaceGridAdapter(requireContext());
        placeAdapter.setOnPlaceClickListener(place -> startActivity(new Intent(requireContext(), PlaceDetailActivity.class)
                .putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.getId())));
        grid.setAdapter(placeAdapter);
        view.findViewById(R.id.btnApplyFilter).setOnClickListener(v -> exploreViewModel.apply());
        view.findViewById(R.id.btnResetFilter).setOnClickListener(v -> {
            exploreViewModel.reset();
            featured.setChecked(false);
        });
        View error = view.findViewById(R.id.exploreErrorState);
        error.findViewById(R.id.btnRetry).setOnClickListener(v -> exploreViewModel.retryResults());

        exploreViewModel.getPlacesState().observe(getViewLifecycleOwner(),
                stateResult -> {
            view.findViewById(R.id.paginationContainer).setVisibility(exploreViewModel.getDisplayedPage() > 0 ? View.VISIBLE : View.GONE);
            view.findViewById(R.id.btnPrev).setEnabled(exploreViewModel.canPrevious());
            view.findViewById(R.id.btnNext).setEnabled(exploreViewModel.canNext());
            ((TextView) view.findViewById(R.id.txtPageIndicator)).setText(getString(
                    R.string.page_indicator_format,
                    exploreViewModel.getDisplayedPage(),
                    Math.max(1, exploreViewModel.getTotalPages())));
            boolean busy = stateResult.getStatus() == UiState.Status.LOADING;
            placeAdapter.setData(stateResult.getData());
            view.findViewById(R.id.progressExplore).setVisibility(busy ? View.VISIBLE : View.GONE);
            view.findViewById(R.id.exploreEmptyState).setVisibility(stateResult.getStatus() == UiState.Status.EMPTY ? View.VISIBLE : View.GONE);
            error.setVisibility(stateResult.getStatus() == UiState.Status.ERROR ? View.VISIBLE : View.GONE);
            ((TextView) error.findViewById(R.id.txtErrorMessage)).setText(stateResult.getMessage());
            view.findViewById(R.id.btnApplyFilter).setEnabled(!busy);
            view.findViewById(R.id.btnResetFilter).setEnabled(!busy);
            ((TextView) view.findViewById(R.id.txtResultCount)).setText(
                    getResources().getQuantityString(
                            R.plurals.result_count_format,
                            exploreViewModel.getTotalItems(),
                            exploreViewModel.getTotalItems()));
        });
        view.findViewById(R.id.btnNext).setOnClickListener(v -> exploreViewModel.next());
        view.findViewById(R.id.btnPrev).setOnClickListener(v -> exploreViewModel.previous());
        exploreViewModel.loadFilters();
        exploreViewModel.loadInitialResults();
    }
    /**
     * Gán nhãn và giá trị cho danh sách chọn, khôi phục lựa chọn rồi đăng ký cập nhật bộ lọc nháp.
     */
    private void bindSpinner(Spinner spinner, List<String> labels, List<String> values, boolean category) {
        spinner.setOnItemSelectedListener(null);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        String selected = category ? exploreViewModel.getCategoryId() : exploreViewModel.getProvince();
        spinner.setSelection(Math.max(0, values.indexOf(selected)));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            /**
             * Lưu danh mục hoặc tỉnh/thành phố vừa chọn khi sự kiện hợp lệ và giá trị thực sự thay đổi.
             */
            @Override public void onItemSelected(AdapterView<?> parent, View row, int position, long id) {
                if (!spinner.isEnabled()
                        || position != spinner.getSelectedItemPosition()
                        || position >= values.size()) return;
                String chosen = values.get(position);
                String current = category ? exploreViewModel.getCategoryId() : exploreViewModel.getProvince();
                if (!Objects.equals(chosen, current)) {
                    if (category) exploreViewModel.setCategoryId(chosen);
                    else exploreViewModel.setProvince(chosen);
                }
            }
            /**
             * Không thay đổi bộ lọc khi Spinner không có mục được chọn.
             */
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }
    /**
     * Hiển thị trạng thái tải, lỗi hoặc rỗng của nguồn bộ lọc và bật/tắt Spinner tương ứng.
     */
    private void renderSource(View root, UiState<?> state, int progressId, int statusId, int retryId, Spinner spinner) {
        boolean loading = state.getStatus() == UiState.Status.LOADING;
        boolean error = state.getStatus() == UiState.Status.ERROR;
        boolean empty = state.getStatus() == UiState.Status.EMPTY;
        root.findViewById(progressId).setVisibility(loading ? View.VISIBLE : View.GONE);
        TextView status = root.findViewById(statusId);
        status.setVisibility(error || empty ? View.VISIBLE : View.GONE);
        status.setText(error ? state.getMessage() : getString(R.string.filter_options_empty));
        root.findViewById(retryId).setVisibility(error ? View.VISIBLE : View.GONE);
        spinner.setEnabled(state.getStatus() == UiState.Status.SUCCESS || empty);
    }
    /**
     * Trả về mã danh mục đang chọn, hoặc null khi ViewModel chưa được khởi tạo.
     */
    public String getSelectedCategoryId() { return exploreViewModel == null ? null : exploreViewModel.getCategoryId(); }
    /**
     * Gỡ adapter và sự kiện Spinner, hủy tải ảnh rồi xóa các tham chiếu và danh sách lựa chọn của view.
     */
    @Override public void onDestroyView() {
        grid.setAdapter(null);
        placeAdapter.cancelPendingImages();
        grid = null;
        placeAdapter = null;
        categorySpinner.setOnItemSelectedListener(null);
        provinceSpinner.setOnItemSelectedListener(null);
        categorySpinner = null;
        provinceSpinner = null;
        categoryIds.clear();
        provinceValues.clear();
        super.onDestroyView();
    }
}
