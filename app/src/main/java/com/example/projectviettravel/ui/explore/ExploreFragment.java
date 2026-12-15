package com.example.projectviettravel.ui.explore;


import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.projectviettravel.R;

public class ExploreFragment extends Fragment {


    public static ExploreFragment newInstance() {
        return new ExploreFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_explore, container, false);
    }

    private String selectedCategory;
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        if (state != null) selectedCategory = state.getString("category_id");
        applyCategory(view);
        getParentFragmentManager().setFragmentResultListener("explore_category", getViewLifecycleOwner(), (key, result) -> {
            selectedCategory = result.getString("category_id");
            applyCategory(view);
        });
    }
    private void applyCategory(View view) {
        String[] ids = {"", "nature", "history", "culture", "beach", "architecture", "ecotourism", "spiritual", "entertainment"};
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(selectedCategory)) ((android.widget.Spinner) view.findViewById(R.id.spinnerCategory)).setSelection(i);
        }
    }
    public String getSelectedCategoryId() { return selectedCategory; }
    @Override
    public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("category_id", selectedCategory);
    }

}
