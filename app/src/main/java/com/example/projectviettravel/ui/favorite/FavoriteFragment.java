package com.example.projectviettravel.ui.favorite;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.projectviettravel.R;
import com.example.projectviettravel.adapter.FavoriteGridAdapter;
import com.example.projectviettravel.data.model.PlaceDetail;
import com.example.projectviettravel.ui.detail.PlaceDetailActivity;
import com.example.projectviettravel.utils.UiState;

public class FavoriteFragment extends Fragment {
    private FavoriteViewModel favoriteViewModel;
    private FavoriteGridAdapter favoriteGridAdapter;
    private GridView grid;
    /**
     * Tạo một Fragment mới để hiển thị danh sách yêu thích.
     */
    public static FavoriteFragment newInstance() { return new FavoriteFragment(); }
    /**
     * Tạo cây giao diện danh sách yêu thích từ file XML.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup parent, Bundle state) {
        return inflater.inflate(R.layout.fragment_favorite, parent, false);
    }
    /**
     * Kết nối danh sách yêu thích với ViewModel và đăng ký mở chi tiết, xóa mục, thử lại cùng quan sát trạng thái.
     */
    @Override
    public void onViewCreated(@NonNull View view, Bundle saved) {
        favoriteViewModel = new ViewModelProvider(this).get(FavoriteViewModel.class);
        grid = view.findViewById(R.id.gridFavoritePlaces);
        favoriteGridAdapter = new FavoriteGridAdapter(requireContext(),
                place -> {
            Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
            intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.getPlaceId());
            startActivity(intent);
                },
                place -> favoriteViewModel.remove(place.getPlaceId()));
        grid.setAdapter(favoriteGridAdapter);
        View error = view.findViewById(R.id.favoriteErrorState);
        error.findViewById(R.id.btnRetry).setOnClickListener(v -> favoriteViewModel.load());

        favoriteViewModel.getState().observe(getViewLifecycleOwner(),
                state -> {
            boolean busy = state.getStatus() == UiState.Status.LOADING;
            favoriteGridAdapter.setData(state.getData(), busy);
            view.findViewById(R.id.progressFavorite).setVisibility(busy ? View.VISIBLE : View.GONE);
            view.findViewById(R.id.favoriteEmptyState).setVisibility(state.getStatus() == UiState.Status.EMPTY ? View.VISIBLE : View.GONE);
            error.setVisibility(state.getStatus() == UiState.Status.ERROR ? View.VISIBLE : View.GONE);
            ((TextView) error.findViewById(R.id.txtErrorMessage)).setText(state.getMessage());
        });
    }
    /**
     * Đọc lại danh sách yêu thích khi quay về màn hình để phản ánh các thay đổi từ nơi khác.
     */
    @Override
    public void onResume() {
        super.onResume();
        if (favoriteViewModel != null) favoriteViewModel.load();
    }

    /**
     * Tách adapter khỏi lưới, hủy tải ảnh và giải phóng tham chiếu giao diện.
     */
    @Override
    public void onDestroyView() {
        grid.setAdapter(null);
        favoriteGridAdapter.dispose();
        grid = null;
        favoriteGridAdapter = null;
        super.onDestroyView();
    }
}
