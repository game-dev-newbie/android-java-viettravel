package com.example.projectviettravel.ui.detail;

import android.os.Bundle;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;
import com.example.projectviettravel.data.model.PlaceDetail;
import com.example.projectviettravel.data.remote.ApiClient;
import com.example.projectviettravel.data.repository.PlaceRepository;
import com.example.projectviettravel.utils.UiState;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.List;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projectviettravel.R;

public class PlaceDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PLACE_ID = "PLACE_ID";
    private String placeId;
    private PlaceDetailViewModel model;
    private androidx.viewpager2.widget.ViewPager2 gallery;
    private com.example.projectviettravel.adapter.GalleryPagerAdapter galleryAdapter;
    private int galleryPage;
    private final androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback galleryCallback = new androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
        @Override public void onPageSelected(int position) { galleryPage = position; updateGalleryCounter(); }
    };
    private void updateGalleryCounter() {
        if (galleryAdapter != null) ((TextView) findViewById(R.id.txtGalleryPosition)).setText(getString(R.string.image_position_format, galleryPage + 1, galleryAdapter.getItemCount()));
    }

    public String getPlaceId() { return placeId; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        placeId = getIntent().getStringExtra(EXTRA_PLACE_ID);
        EdgeToEdge.enable(this);
        androidx.core.view.WindowInsetsControllerCompat barController =
                androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        barController.setAppearanceLightStatusBars(true);
        barController.setAppearanceLightNavigationBars(true);
        setContentView(R.layout.activity_place_detail);
        ((com.google.android.material.appbar.MaterialToolbar) findViewById(R.id.toolbarPlaceDetail)).setNavigationOnClickListener(v -> finish());
        galleryPage = savedInstanceState == null ? 0 : savedInstanceState.getInt("gallery_page", 0);
        gallery = findViewById(R.id.galleryViewPager);
        gallery.registerOnPageChangeCallback(galleryCallback);
        model = new ViewModelProvider(this, new PlaceDetailViewModel.Factory(new PlaceRepository(ApiClient.getService()))).get(PlaceDetailViewModel.class);
        View error = findViewById(R.id.detailErrorState);
        error.findViewById(R.id.btnRetry).setOnClickListener(v -> model.retry());
        model.setFavoriteRepository(com.example.projectviettravel.data.repository.FavoriteRepository.getInstance(getApplicationContext()));
        com.google.android.material.button.MaterialButton favorite = findViewById(R.id.btnFavorite);
        favorite.setEnabled(false);
        favorite.setOnClickListener(v -> {
            favorite.setChecked(Boolean.TRUE.equals(model.getFavoriteState().getValue().getData()));
            model.toggleFavorite();
        });
        model.getFavoriteState().observe(this, state -> {
            favorite.setChecked(Boolean.TRUE.equals(state.getData()));
            favorite.setEnabled(state.getStatus() != UiState.Status.LOADING && model.getState().getValue().getData() != null);
            if (state.getStatus() == UiState.Status.ERROR)
                com.google.android.material.snackbar.Snackbar.make(favorite, state.getMessage(), com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                        .setAction(R.string.filter_retry, v -> model.refreshFavorite()).show();
        });
        findViewById(R.id.galleryPlaceholder).setVisibility(View.GONE);
        ((View) findViewById(R.id.galleryViewPager).getParent()).setVisibility(View.GONE);
        model.getState().observe(this, state -> {
            findViewById(R.id.progressDetail).setVisibility(state.getStatus() == UiState.Status.LOADING ? View.VISIBLE : View.GONE);
            error.setVisibility(state.getStatus() == UiState.Status.ERROR ? View.VISIBLE : View.GONE);
            ((TextView) error.findViewById(R.id.txtErrorMessage)).setText(state.getMessage());
            findViewById(R.id.detailScrollView).setVisibility(state.getData() != null ? View.VISIBLE : View.GONE);
            if (state.getData() != null) bindDetail(state.getData());
        });
        model.load(placeId);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    private boolean present(String value) { return value != null && !value.trim().isEmpty(); }
    private boolean text(int id, String value) {
        TextView text = findViewById(id);
        text.setText(value);
        text.setVisibility(present(value) ? View.VISIBLE : View.GONE);
        return present(value);
    }
    private void section(int id, String value) {
        View section = findViewById(id);
        section.setVisibility(present(value) ? View.VISIBLE : View.GONE);
        ((TextView) section.findViewById(R.id.txtSectionContent)).setText(value);
    }
    private boolean row(int rowId, int textId, String value) {
        findViewById(rowId).setVisibility(present(value) ? View.VISIBLE : View.GONE);
        return text(textId, value);
    }
    private boolean chips(int groupId, List<String> values) {
        ChipGroup group = findViewById(groupId);
        group.removeAllViews();
        if (values != null) for (String value : values) if (present(value)) {
            Chip chip = new Chip(this); chip.setText(value); chip.setCheckable(false);
            group.addView(chip);
        }
        group.setVisibility(group.getChildCount() > 0 ? View.VISIBLE : View.GONE);
        return group.getChildCount() > 0;
    }
    private void link(int id, String value, boolean phone) {
        TextView target = findViewById(id);
        target.setOnClickListener(null);
        if (!present(value)) return;
        Uri uri = phone ? Uri.fromParts("tel", value, null) : Uri.parse(value);
        if (!phone && !"https".equalsIgnoreCase(uri.getScheme()) && !"http".equalsIgnoreCase(uri.getScheme())) return;
        target.setOnClickListener(v -> {
            try { startActivity(new Intent(phone ? Intent.ACTION_DIAL : Intent.ACTION_VIEW, uri)); }
            catch (ActivityNotFoundException error) { Toast.makeText(this, R.string.cannot_open_link, Toast.LENGTH_SHORT).show(); }
        });
    }
    @Override protected void onResume() { super.onResume(); if (model != null) model.refreshFavorite(); }
    private void bindDetail(PlaceDetail detail) {
        findViewById(R.id.btnFavorite).setEnabled(model.getFavoriteState().getValue().getStatus() != UiState.Status.LOADING);
        bindGallery(detail);

        text(R.id.txtPlaceName, detail.getName());
        text(R.id.txtPlaceProvince, detail.getProvince());
        text(R.id.txtPlaceAddress, detail.getAddress());
        chips(R.id.chipGroupCategories, detail.getCategoryIds());
        section(R.id.sectionIntroduction, detail.getDescription());
        section(R.id.sectionHistory, detail.getHistory());
        section(R.id.sectionCulturalValue, detail.getCulturalValue());
        section(R.id.sectionHighlights, detail.getHighlights());
        section(R.id.sectionArchitecture, detail.getArchitecture());
        boolean visitor = row(R.id.rowOpeningHours, R.id.txtOpeningHours, detail.getOpeningHours());
        visitor |= row(R.id.rowTicketPrice, R.id.txtTicketPrice, detail.getTicketPriceInfo());
        visitor |= row(R.id.rowRecommendedDuration, R.id.txtRecommendedDuration, detail.getRecommendedDuration());
        visitor |= row(R.id.rowBestTimeToVisit, R.id.txtBestTimeToVisit, detail.getBestTimeToVisit());
        visitor |= row(R.id.rowTransportation, R.id.txtTransportation, detail.getTransportation());
        visitor |= row(R.id.rowVisitTips, R.id.txtVisitTips, detail.getVisitTips());
        findViewById(R.id.sectionVisitorInformation).setVisibility(visitor ? View.VISIBLE : View.GONE);
        findViewById(R.id.sectionActivities).setVisibility(chips(R.id.sectionActivitiesChips, detail.getActivities()) ? View.VISIBLE : View.GONE);
        findViewById(R.id.sectionTags).setVisibility(chips(R.id.sectionTagsChips, detail.getTags()) ? View.VISIBLE : View.GONE);
        boolean contact = row(R.id.rowOfficialWebsite, R.id.txtOfficialWebsite, detail.getOfficialWebsite());
        contact |= row(R.id.rowContactPhone, R.id.txtContactPhone, detail.getContactPhone());
        contact |= row(R.id.rowWikipediaUrl, R.id.txtWikipediaUrl, detail.getWikipediaUrl());
        contact |= row(R.id.rowSourceUrl, R.id.txtSourceUrl, detail.getSourceUrl());
        contact |= row(R.id.rowLastUpdated, R.id.txtLastUpdated, detail.getLastUpdatedAt());
        contact |= row(R.id.rowVerifiedDate, R.id.txtVerifiedDate, detail.getVerifiedAt());
        findViewById(R.id.sectionContactSources).setVisibility(contact ? View.VISIBLE : View.GONE);
        link(R.id.txtOfficialWebsite, detail.getOfficialWebsite(), false);
        link(R.id.txtWikipediaUrl, detail.getWikipediaUrl(), false);
        link(R.id.txtSourceUrl, detail.getSourceUrl(), false);
        link(R.id.txtContactPhone, detail.getContactPhone(), true);
    }
    private void bindGallery(PlaceDetail detail) {
        java.util.ArrayList<com.example.projectviettravel.data.model.PlaceImage> images = new java.util.ArrayList<>();
        java.util.ArrayList<String> urls = new java.util.ArrayList<>();
        if (detail.getImages() != null) for (com.example.projectviettravel.data.model.PlaceImage image : detail.getImages()) {
            if (image != null && present(image.getUrl())) { images.add(image); urls.add(image.getUrl()); }
        }
        ((View) gallery.getParent()).setVisibility(images.isEmpty() ? View.GONE : View.VISIBLE);
        if (galleryAdapter != null) galleryAdapter.dispose();
        int selected = galleryPage;
        galleryAdapter = new com.example.projectviettravel.adapter.GalleryPagerAdapter(images, position ->
                startActivity(new Intent(this, com.example.projectviettravel.ui.imageviewer.ImageViewerActivity.class)
                        .putStringArrayListExtra("IMAGE_URLS", urls).putExtra("IMAGE_POSITION", position)));
        gallery.setAdapter(galleryAdapter);
        galleryPage = Math.max(0, Math.min(selected, images.size() - 1));
        gallery.setCurrentItem(galleryPage, false);
        updateGalleryCounter();
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("gallery_page", galleryPage); super.onSaveInstanceState(out);
    }
    @Override protected void onDestroy() {
        gallery.unregisterOnPageChangeCallback(galleryCallback); gallery.setAdapter(null);
        if (galleryAdapter != null) galleryAdapter.dispose();
        super.onDestroy();
    }
}
