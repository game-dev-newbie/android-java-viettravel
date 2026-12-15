package com.example.projectviettravel.adapter;
import android.content.Context;
import android.view.*;
import android.widget.*;
import com.example.projectviettravel.R;
import com.example.projectviettravel.data.model.FavoritePlace;
import com.squareup.picasso.Picasso;
import java.util.*;
import java.util.function.Consumer;
public class FavoriteGridAdapter extends BaseAdapter {
    private final LayoutInflater inflater;
    private final Consumer<FavoritePlace> open, remove;
    private final List<FavoritePlace> rows = new ArrayList<>();
    private final Object tag = new Object();
    private boolean busy;
    public FavoriteGridAdapter(Context context, Consumer<FavoritePlace> open, Consumer<FavoritePlace> remove) {
        inflater = LayoutInflater.from(context); this.open = open; this.remove = remove;
    }
    public void setData(List<FavoritePlace> data, boolean busy) {
        rows.clear(); if (data != null) rows.addAll(data); this.busy = busy; notifyDataSetChanged();
    }
    public int getCount() { return rows.size(); }
    public FavoritePlace getItem(int position) { return rows.get(position); }
    public long getItemId(int position) { return position; }
    public View getView(int position, View view, ViewGroup parent) {
        Holder h;
        if (view == null) { view = inflater.inflate(R.layout.item_favorite_place, parent, false); h = new Holder(view); view.setTag(h); }
        else h = (Holder) view.getTag();
        FavoritePlace p = getItem(position);
        h.name.setText(p.getName()); h.province.setText(p.getProvince()); h.description.setText(p.getShortDescription());
        Picasso.get().cancelRequest(h.image); h.image.setImageResource(R.drawable.ic_placeholder);
        if (p.getThumbnailUrl() != null && !p.getThumbnailUrl().trim().isEmpty())
            Picasso.get().load(p.getThumbnailUrl().trim()).tag(tag).placeholder(R.drawable.ic_placeholder).error(R.drawable.ic_error).fit().centerCrop().into(h.image);
        view.setOnClickListener(v -> open.accept(p));
        h.remove.setEnabled(!busy); h.remove.setOnClickListener(v -> remove.accept(p));
        return view;
    }
    public void dispose() { Picasso.get().cancelTag(tag); }
    private static class Holder {
        ImageView image; TextView name, province, description; View remove;
        Holder(View view) {
            image = view.findViewById(R.id.imgFavoriteThumbnail); name = view.findViewById(R.id.txtFavoriteName);
            province = view.findViewById(R.id.txtFavoriteProvince); description = view.findViewById(R.id.txtFavoriteDescription);
            remove = view.findViewById(R.id.btnRemoveFavorite);
        }
    }
}
