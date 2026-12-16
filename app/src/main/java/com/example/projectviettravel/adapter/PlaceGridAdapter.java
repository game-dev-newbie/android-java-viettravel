package com.example.projectviettravel.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.projectviettravel.R;
import com.example.projectviettravel.data.model.Place;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class PlaceGridAdapter extends BaseAdapter {
    public interface OnPlaceClickListener { void onClick(Place place); }
    private OnPlaceClickListener clickListener;
    public void setOnPlaceClickListener(OnPlaceClickListener listener) { clickListener = listener; }
    private final LayoutInflater inflater;
    private final Picasso picasso;
    private final Object imageRequestTag = new Object();
    private final List<Place> places = new ArrayList<>();

    public PlaceGridAdapter(Context context) {
        inflater = LayoutInflater.from(context);
        picasso = Picasso.get();
    }

    public void setData(List<Place> newPlaces) {
        places.clear();
        if (newPlaces != null) {
            for (Place place : newPlaces) {
                if (place != null) {
                    places.add(place);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void cancelPendingImages() {
        picasso.cancelTag(imageRequestTag);
    }

    @Override
    public int getCount() {
        return places.size();
    }

    @Override
    public Place getItem(int position) {
        return places.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_place, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Place place = getItem(position);
        convertView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onClick(place);
        });

        holder.txtPlaceName.setText(orEmpty(place.getName()));
        holder.txtPlaceProvince.setText(orEmpty(place.getProvince()));
        holder.txtShortDescription.setText(orEmpty(place.getShortDescription()));

        // Reset recycled targets before either scheduling a new image or handling
        // an absent URL, including requests still waiting for fit() to measure.
        picasso.cancelRequest(holder.imgPlaceThumbnail);
        holder.imgPlaceThumbnail.setImageResource(R.drawable.ic_placeholder);
        String url = place.getThumbnailUrl();
        if (url != null && !url.trim().isEmpty()) {
            picasso.load(url.trim())
                    .tag(imageRequestTag)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .fit()
                    .centerCrop()
                    .into(holder.imgPlaceThumbnail);
        }
        return convertView;
    }

    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }

    private static class ViewHolder {
        ImageView imgPlaceThumbnail;
        TextView txtPlaceName, txtPlaceProvince, txtShortDescription;
        ViewHolder(View convertView) {
            imgPlaceThumbnail = convertView.findViewById(R.id.imgPlaceThumbnail);
            txtPlaceName = convertView.findViewById(R.id.txtPlaceName);
            txtPlaceProvince = convertView.findViewById(R.id.txtPlaceProvince);
            txtShortDescription = convertView.findViewById(R.id.txtShortDescription);

        }
    }
}
