package com.example.projectviettravel.ui.search;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.*;
import android.text.*;
import androidx.lifecycle.ViewModelProvider;
import com.example.projectviettravel.adapter.PlaceGridAdapter;
import com.example.projectviettravel.ui.detail.PlaceDetailActivity;
import com.example.projectviettravel.utils.UiState;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projectviettravel.R;
import com.google.android.material.appbar.MaterialToolbar;

public class SearchActivity extends AppCompatActivity {
    private PlaceGridAdapter adapter;
    private GridView grid;
    private EditText input;
    private TextWatcher watcher;

    /**
     * Khởi tạo ô tìm kiếm và lưới kết quả, kết nối thay đổi từ khóa với ViewModel và khôi phục tìm kiếm đã lưu.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        androidx.core.view.WindowInsetsControllerCompat barController =
                androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        barController.setAppearanceLightStatusBars(true);
        barController.setAppearanceLightNavigationBars(true);
        setContentView(R.layout.activity_search);

        ((MaterialToolbar) findViewById(R.id.toolbarSearch)).setNavigationOnClickListener(v -> finish());
        SearchViewModel searchViewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        input = findViewById(R.id.edtSearch);
        input.setSaveEnabled(false);
        input.setText(searchViewModel.getQuery());
        input.setSelection(input.length());

        grid = findViewById(R.id.gridSearchResults);
        adapter = new PlaceGridAdapter(this);
        adapter.setOnPlaceClickListener(
                place -> {
                    Intent intent = new Intent(this, PlaceDetailActivity.class);
                    intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.getId());
                    startActivity(intent);
                });
        grid.setAdapter(adapter);

        watcher = new TextWatcher() {
            /**
             * Không xử lý ở thời điểm trước khi văn bản thay đổi; việc cập nhật từ khóa nằm ở onTextChanged.
             */
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            /**
             * Chuyển từ khóa mới sang ViewModel để xử lý debounce và tìm kiếm.
             */
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchViewModel.queryChanged(s.toString());
            }
            /**
             * Không chỉnh sửa thêm văn bản sau khi nhập; từ khóa đã được gửi trong onTextChanged.
             */
            public void afterTextChanged(Editable text) { }
        };
        input.addTextChangedListener(watcher);
        findViewById(R.id.btnClearSearch).setOnClickListener(v -> input.setText(""));

        View error = findViewById(R.id.searchErrorState);
        error.findViewById(R.id.btnRetry).setOnClickListener(v -> searchViewModel.retry());

        View empty = findViewById(R.id.searchEmptyState);
        searchViewModel.getState().observe(this, state -> {
            adapter.setData(state.getData());
            boolean initial = state.getStatus() == UiState.Status.IDLE;
            findViewById(R.id.progressSearch).setVisibility(state.getStatus() == UiState.Status.LOADING ? View.VISIBLE : View.GONE);
            empty.setVisibility(initial || state.getStatus() == UiState.Status.EMPTY ? View.VISIBLE : View.GONE);
            ((TextView) empty.findViewById(R.id.txtEmptyTitle)).setText(initial ? R.string.search_initial_title : R.string.search_no_results_title);
            ((TextView) empty.findViewById(R.id.txtEmptyMessage)).setText(initial ? R.string.search_initial_message : R.string.search_no_results_message);
            error.setVisibility(state.getStatus() == UiState.Status.ERROR ? View.VISIBLE : View.GONE);
            ((TextView) error.findViewById(R.id.txtErrorMessage)).setText(state.getMessage());
        });
        searchViewModel.restore();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    /**
     * Gỡ bộ theo dõi nhập liệu, tách adapter và hủy tải ảnh của kết quả tìm kiếm.
     */
    @Override protected void onDestroy() {
        input.removeTextChangedListener(watcher);
        grid.setAdapter(null);
        adapter.cancelPendingImages();
        super.onDestroy();
    }
}
