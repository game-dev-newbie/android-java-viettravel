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
    private final Context context;
    private final List<Place> places = new ArrayList<>();

    public PlaceGridAdapter(Context context) {
        this.context = context;
    }

    public void setData(List<Place> newPlaces) {
        places.clear();

        if (newPlaces != null) {
            places.addAll(newPlaces);
        }

        notifyDataSetChanged();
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
        ViewHolder holder = new ViewHolder();
        if (convertView == null) {
            convertView = LayoutInflater
                    .from(context)
                    .inflate(R.layout.item_place, parent, false);

            holder.imgPlaceThumbnail = convertView.findViewById(R.id.imgPlaceThumbnail);
            holder.txtPlaceName = convertView.findViewById(R.id.txtPlaceName);
            holder.txtPlaceProvince = convertView.findViewById(R.id.txtPlaceProvince);
            holder.txtShortDescription = convertView.findViewById(R.id.txtShortDescription);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Place place = getItem(position);
        holder.txtPlaceName.setText(place.getName());
        holder.txtPlaceProvince.setText(place.getProvince() != null ? place.getProvince() : "");
        holder.txtShortDescription.setText(place.getShortDescription() != null ? place.getShortDescription() : "");

        String imgUrl = place.getThumbnailUrl();
        if (imgUrl != null && !imgUrl.trim().isEmpty()) {
            Picasso.get()
                    .load(imgUrl)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .fit()
                    .centerCrop()
                    .into(holder.imgPlaceThumbnail);
        } else {
            Picasso.get()
                    .cancelRequest(holder.imgPlaceThumbnail);
            holder.imgPlaceThumbnail.setImageResource(R.drawable.ic_placeholder);
        }
        return convertView;
    }
    private static class ViewHolder {
        ImageView imgPlaceThumbnail;

        TextView txtPlaceName;
        TextView txtPlaceProvince;
        TextView txtShortDescription;
    }
}
