package com.example.projectviettravel.ui.main;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.*;
import androidx.lifecycle.Lifecycle;
import com.example.projectviettravel.R;
import com.example.projectviettravel.ui.home.HomeFragment;
import com.example.projectviettravel.ui.explore.ExploreFragment;
import com.example.projectviettravel.ui.favorite.FavoriteFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    private BottomNavigationView navigation;
    private int selected = R.id.nav_home;
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        EdgeToEdge.enable(this);
        androidx.core.view.WindowInsetsControllerCompat barController =
                androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        barController.setAppearanceLightStatusBars(true);
        barController.setAppearanceLightNavigationBars(true);
        setContentView(R.layout.activity_main);

        navigation = findViewById(R.id.bottomNavigation);
        if (state != null) {
            selected = state.getInt("selected_tab", R.id.nav_home);
        }

        navigation.setSelectedItemId(selected);
        navigation.setOnItemSelectedListener(item -> {
            selectTab(item.getItemId());
            return true;
        });
        selectTab(selected);
    }
    private void selectTab(int id) {
        String tag = Integer.toString(id);
        FragmentManager manager = getSupportFragmentManager();
        Fragment target = manager.findFragmentByTag(tag);
        FragmentTransaction transaction = manager.beginTransaction();
        if (target == null) {
            target = id == R.id.nav_explore
                    ? new ExploreFragment()
                    : id == R.id.nav_favorite
                      ? new FavoriteFragment()
                      : new HomeFragment();
            transaction.add(R.id.fragmentContainer, target, tag);
        }
        for (Fragment fragment : manager.getFragments()) {
            if (fragment != target) {
                transaction.hide(fragment)
                        .setMaxLifecycle(fragment, Lifecycle.State.STARTED);
            }
        }
        transaction.show(target)
                .setMaxLifecycle(target, Lifecycle.State.RESUMED)
                .setPrimaryNavigationFragment(target)
                .commitNow();
        selected = id;
    }
    public void openExplore(String categoryId) {
        Bundle result = new Bundle();
        result.putString("category_id", categoryId);
        getSupportFragmentManager().setFragmentResult("explore_category", result);
        navigation.setSelectedItemId(R.id.nav_explore);
    }
    @Override
    protected void onSaveInstanceState(Bundle out) {
        out.putInt("selected_tab", selected);
        super.onSaveInstanceState(out);
    }
}
