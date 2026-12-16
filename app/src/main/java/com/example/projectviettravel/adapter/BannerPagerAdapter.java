package com.example.projectviettravel.adapter;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.projectviettravel.R;
import com.example.projectviettravel.data.model.Place;
import com.squareup.picasso.Picasso;
import java.util.*;

public class BannerPagerAdapter extends RecyclerView.Adapter<BannerPagerAdapter.Holder> {
    private final List<Place> places = new ArrayList<>();
    private final Object imageTag = new Object();
    private final PlaceGridAdapter.OnPlaceClickListener listener;
    private final Picasso picasso;
    public BannerPagerAdapter(PlaceGridAdapter.OnPlaceClickListener listener) {
        this.listener = listener;
        picasso = Picasso.get();
    }

    public void setData(List<Place> data) {
        places.clear();
        if (data != null) places.addAll(data);
        notifyDataSetChanged();
    }
    public void cancelPendingImages() { picasso.cancelTag(imageTag); }

    @Override
    public int getItemCount() { return places.size(); }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_banner, parent, false));
    }
    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Place place = places.get(position);

        h.txtBannerTitle.setText(place.getName());
        h.txtBannerDescription.setText(place.getShortDescription());
        picasso.cancelRequest(h.imgBanner);
        h.imgBanner.setImageResource(R.drawable.ic_placeholder);

        String url = place.getThumbnailUrl();
        if (url != null && !url.trim().isEmpty()) {
            picasso.load(url.trim())
                    .tag(imageTag)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .fit()
                    .centerCrop()
                    .into(h.imgBanner);
        }
        h.itemView.setOnClickListener(v -> listener.onClick(place));
    }
    @Override
    public void onViewRecycled(@NonNull Holder h) {
        picasso.cancelRequest(h.imgBanner);
        h.itemView.setOnClickListener(null);
        super.onViewRecycled(h);
    }
    static class Holder extends RecyclerView.ViewHolder {
        final ImageView imgBanner;
        final TextView txtBannerTitle, txtBannerDescription;
        Holder(View view) {
            super(view);
            imgBanner = view.findViewById(R.id.imgBanner);
            txtBannerTitle = view.findViewById(R.id.txtBannerTitle);
            txtBannerDescription = view.findViewById(R.id.txtBannerDescription);
        }
    }
}
