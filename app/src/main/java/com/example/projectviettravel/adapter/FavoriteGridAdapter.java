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
    /**
     * Khởi tạo adapter danh sách yêu thích với callback mở chi tiết và xóa địa điểm.
     */
    public FavoriteGridAdapter(Context context, Consumer<FavoritePlace> open, Consumer<FavoritePlace> remove) {
        inflater = LayoutInflater.from(context);
        this.open = open;
        this.remove = remove;
        picasso = Picasso.get();
    }
    /**
     * Thay danh sách yêu thích và trạng thái bận rồi thông báo cập nhật giao diện.
     */
    public void setData(List<FavoritePlace> data, boolean busy) {
        rows.clear();
        if (data != null) {
            rows.addAll(data);
        }
        this.busy = busy;
        notifyDataSetChanged();
    }
    /**
     * Trả về số phần tử hiện có để GridView tạo các ô tương ứng.
     */
    @Override
    public int getCount() { return rows.size(); }

    /**
     * Trả về địa điểm tại vị trí được yêu cầu trong danh sách của adapter.
     */
    @Override
    public FavoritePlace getItem(int position) { return rows.get(position); }

    /**
     * Dùng vị trí trong danh sách làm mã nhận diện ô cho GridView.
     */
    @Override
    public long getItemId(int position) { return position; }

    /**
     * Tạo hoặc tái sử dụng thẻ yêu thích, tải ảnh và đăng ký mở/xóa địa điểm; khóa nút xóa khi đang bận.
     */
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
    /**
     * Hủy toàn bộ yêu cầu tải ảnh của adapter khi giao diện không còn sử dụng.
     */
    public void dispose() { Picasso.get().cancelTag(tag); }
    private static class ViewHolder {
        ImageView imgFavoriteThumbnail;
        TextView txtFavoriteName, txtFavoriteProvince, txtFavoriteDescription;
        View btnRemoveFavorite;
        /**
         * Lưu tham chiếu các view con của thẻ để tái sử dụng khi gán dữ liệu.
         */
        ViewHolder(View convertView) {
            imgFavoriteThumbnail = convertView.findViewById(R.id.imgFavoriteThumbnail);
            txtFavoriteName = convertView.findViewById(R.id.txtFavoriteName);
            txtFavoriteProvince = convertView.findViewById(R.id.txtFavoriteProvince);
            txtFavoriteDescription = convertView.findViewById(R.id.txtFavoriteDescription);
            btnRemoveFavorite = convertView.findViewById(R.id.btnRemoveFavorite);
        }
    }
}
