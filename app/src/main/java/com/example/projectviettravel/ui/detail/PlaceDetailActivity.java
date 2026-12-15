package com.example.projectviettravel.ui.detail;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projectviettravel.R;

public class PlaceDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PLACE_ID = "PLACE_ID";
    private String placeId;

    public String getPlaceId() { return placeId; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        placeId = getIntent().getStringExtra(EXTRA_PLACE_ID);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_place_detail);
        ((com.google.android.material.appbar.MaterialToolbar) findViewById(R.id.toolbarPlaceDetail)).setNavigationOnClickListener(v -> finish());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
