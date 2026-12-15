package com.example.projectviettravel.ui.imageviewer;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projectviettravel.R;

public class ImageViewerActivity extends AppCompatActivity {
    private androidx.viewpager2.widget.ViewPager2 pager;
    private com.example.projectviettravel.adapter.ImageViewerPagerAdapter adapter;
    private final androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback callback = new androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
        @Override public void onPageSelected(int position) { updateCounter(); }
    };
    private void updateCounter() {
        ((android.widget.TextView) findViewById(R.id.txtImagePosition)).setText(getString(R.string.image_position_format,
                adapter.getItemCount() == 0 ? 0 : pager.getCurrentItem() + 1, adapter.getItemCount()));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        androidx.core.view.WindowInsetsControllerCompat barController =
                androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        barController.setAppearanceLightStatusBars(true);
        barController.setAppearanceLightNavigationBars(true);
        setContentView(R.layout.activity_image_viewer);
        findViewById(R.id.viewerPlaceholder).setVisibility(android.view.View.GONE);
        findViewById(R.id.btnCloseViewer).setOnClickListener(v -> finish());
        java.util.ArrayList<String> urls = getIntent().getStringArrayListExtra("IMAGE_URLS");
        java.util.List<com.example.projectviettravel.data.model.PlaceImage> images = new java.util.ArrayList<>();
        if (urls != null) for (String url : urls) if (url != null && !url.trim().isEmpty()) {
            com.example.projectviettravel.data.model.PlaceImage image = new com.example.projectviettravel.data.model.PlaceImage();
            image.setUrl(url); images.add(image);
        }
        pager = findViewById(R.id.imageViewerPager);
        adapter = new com.example.projectviettravel.adapter.ImageViewerPagerAdapter(images);
        pager.setAdapter(adapter);
        pager.registerOnPageChangeCallback(callback);
        int position = savedInstanceState == null ? getIntent().getIntExtra("IMAGE_POSITION", 0) : savedInstanceState.getInt("position", 0);
        pager.setCurrentItem(Math.max(0, Math.min(position, images.size() - 1)), false);
        updateCounter();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    @Override protected void onSaveInstanceState(Bundle out) { out.putInt("position", pager.getCurrentItem()); super.onSaveInstanceState(out); }
    @Override protected void onDestroy() { pager.unregisterOnPageChangeCallback(callback); pager.setAdapter(null); adapter.dispose(); super.onDestroy(); }
}
