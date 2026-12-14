package com.example.projectviettravel.ui.home;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.projectviettravel.R;
import com.example.projectviettravel.adapter.PlaceGridAdapter;
import com.example.projectviettravel.data.remote.ApiClient;
import com.example.projectviettravel.data.repository.PlaceRepository;

public class HomeFragment extends Fragment {

    private HomeViewModel viewModel;
    private PlaceGridAdapter placeAdapter;
    private GridView gridNature;
    private ViewGroup categoryContainer;
    public static HomeFragment newInstance() {
        return new HomeFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        initViewModel();
        View sectionView = setupCategorySection();
        setupAdapter(sectionView);
        setupListeners();
        observeViewModel(view);

        if (viewModel.getPlaces().getValue() == null
                || viewModel.getPlaces()
                .getValue().isEmpty()) {

            viewModel.loadPlaces("nature");
        }
    }

    private void initViews(View rootView) {
        categoryContainer = rootView.findViewById(R.id.categorySectionsContainer);
    }
    private void initViewModel() {
        PlaceRepository placeRepository = new PlaceRepository(ApiClient.getService());

        HomeViewModel.Factory factory = new HomeViewModel.Factory(placeRepository);

        viewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);
    }
    private View setupCategorySection() {
        categoryContainer.removeAllViews();

        View sectionView = LayoutInflater
                .from(requireContext())
                .inflate(
                        R.layout.item_home_category_section,
                        categoryContainer,
                        false);

        TextView txtCategoryName = sectionView.findViewById(R.id.txtCategoryName);
        txtCategoryName.setText(R.string.category_nature);
        categoryContainer.addView(sectionView);

        return sectionView;
    }
    private void setupAdapter(View sectionView) {
        gridNature = sectionView.findViewById(R.id.gridCategoryPlaces);

        placeAdapter = new PlaceGridAdapter(requireContext());
        gridNature.setAdapter(placeAdapter);
    }
    private void setupListeners() {

    }
    private void observeViewModel(View rootView) {
        viewModel.getPlaces().observe(getViewLifecycleOwner(), places -> {
            if (placeAdapter != null) {
                placeAdapter.setData(places);
            }
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading -> {
            View loading = rootView.findViewById(R.id.progressHome);
            if(isLoading) {
                loading.setVisibility(VISIBLE);
            }
            loading.setVisibility(GONE);

        });

        viewModel.getError().observe(getViewLifecycleOwner(), message -> {
            if(message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        gridNature = null;
        categoryContainer = null;
        placeAdapter = null;
    }
}