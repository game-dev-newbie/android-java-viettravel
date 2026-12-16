package com.example.projectviettravel.ui.imageviewer;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.projectviettravel.R;
import com.example.projectviettravel.adapter.ImageViewerPagerAdapter;
import com.example.projectviettravel.data.model.PlaceImage;

import java.util.ArrayList;
import java.util.List;

public class ImageViewerActivity extends AppCompatActivity {
    private ViewPager2 pager;
    private ImageViewerPagerAdapter adapter;
    private final ViewPager2.OnPageChangeCallback callback = new ViewPager2.OnPageChangeCallback() {
        @Override public void onPageSelected(int position) { updateCounter(); }
    };
    private void updateCounter() {
        ((TextView) findViewById(R.id.txtImagePosition)).setText(
                getString(R.string.image_position_format,
                        adapter.getItemCount() == 0 ? 0 : pager.getCurrentItem() + 1,
                        adapter.getItemCount()));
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

        ArrayList<String> urls = getIntent().getStringArrayListExtra("IMAGE_URLS");
        List<PlaceImage> images = new java.util.ArrayList<>();

        if (urls != null) {
            for (String url : urls) {
                if (url != null && !url.trim().isEmpty()) {
                    PlaceImage image = new PlaceImage();
                    image.setUrl(url);
                    images.add(image);
                }
            }
        }
        pager = findViewById(R.id.imageViewerPager);
        adapter = new ImageViewerPagerAdapter(images);
        pager.setAdapter(adapter);
        pager.registerOnPageChangeCallback(callback);

        int position = savedInstanceState == null
                ? getIntent().getIntExtra("IMAGE_POSITION", 0)
                : savedInstanceState.getInt("position", 0);

        pager.setCurrentItem(Math.max(0, Math.min(position, images.size() - 1)), false);
        updateCounter();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    @Override
    protected void onSaveInstanceState(Bundle out) {
        out.putInt("position", pager.getCurrentItem());
        super.onSaveInstanceState(out);
    }

    @Override
    protected void onDestroy() {
        pager.unregisterOnPageChangeCallback(callback);
        pager.setAdapter(null);
        adapter.dispose();
        super.onDestroy();
    }
}
