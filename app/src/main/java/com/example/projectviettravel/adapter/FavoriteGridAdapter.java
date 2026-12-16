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
    private final Picasso picasso;
    private boolean busy;
    public FavoriteGridAdapter(Context context, Consumer<FavoritePlace> open, Consumer<FavoritePlace> remove) {
        inflater = LayoutInflater.from(context);
        this.open = open;
        this.remove = remove;
        picasso = Picasso.get();
    }
    public void setData(List<FavoritePlace> data, boolean busy) {
        rows.clear();
        if (data != null) {
            rows.addAll(data);
        }
        this.busy = busy;
        notifyDataSetChanged();
    }
    @Override
    public int getCount() { return rows.size(); }

    @Override
    public FavoritePlace getItem(int position) { return rows.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_favorite_place, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        FavoritePlace p = getItem(position);

        holder.txtFavoriteName.setText(p.getName());
        holder.txtFavoriteProvince.setText(p.getProvince());
        holder.txtFavoriteDescription.setText(p.getShortDescription());
        picasso.cancelRequest(holder.imgFavoriteThumbnail);
        holder.imgFavoriteThumbnail.setImageResource(R.drawable.ic_placeholder);

        if (p.getThumbnailUrl() != null && !p.getThumbnailUrl().trim().isEmpty()) {
            picasso.load(p.getThumbnailUrl().trim())
                    .tag(tag)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .fit()
                    .centerCrop()
                    .into(holder.imgFavoriteThumbnail);
        }
        convertView.setOnClickListener(v -> open.accept(p));
        holder.btnRemoveFavorite.setEnabled(!busy);
        holder.btnRemoveFavorite.setOnClickListener(v -> remove.accept(p));
        return convertView;
    }
    public void dispose() { Picasso.get().cancelTag(tag); }
    private static class ViewHolder {
        ImageView imgFavoriteThumbnail;
        TextView txtFavoriteName, txtFavoriteProvince, txtFavoriteDescription;
        View btnRemoveFavorite;
        ViewHolder(View convertView) {
            imgFavoriteThumbnail = convertView.findViewById(R.id.imgFavoriteThumbnail);
            txtFavoriteName = convertView.findViewById(R.id.txtFavoriteName);
            txtFavoriteProvince = convertView.findViewById(R.id.txtFavoriteProvince);
            txtFavoriteDescription = convertView.findViewById(R.id.txtFavoriteDescription);
            btnRemoveFavorite = convertView.findViewById(R.id.btnRemoveFavorite);
        }
    }
}
