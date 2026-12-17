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
    public interface OnPlaceClickListener {
        /**
         * Nhận địa điểm được người dùng nhấn để bên sử dụng adapter xử lý.
         */
        void onClick(Place place);
    }
    private OnPlaceClickListener clickListener;
    /**
     * Gán hoặc gỡ callback xử lý khi người dùng nhấn vào thẻ địa điểm.
     */
    public void setOnPlaceClickListener(OnPlaceClickListener listener) { clickListener = listener; }
    private final LayoutInflater inflater;
    private final Picasso picasso;
    private final Object imageRequestTag = new Object();
    private final List<Place> places = new ArrayList<>();

    /**
     * Khởi tạo bộ tạo giao diện thẻ địa điểm và Picasso để tải ảnh.
     */
    public PlaceGridAdapter(Context context) {
        inflater = LayoutInflater.from(context);
        picasso = Picasso.get();
    }

    /**
     * Thay danh sách địa điểm, bỏ các phần tử null và thông báo GridView cập nhật giao diện.
     */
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

    /**
     * Hủy toàn bộ yêu cầu tải ảnh mang thẻ riêng của adapter.
     */
    public void cancelPendingImages() {
        picasso.cancelTag(imageRequestTag);
    }

    /**
     * Trả về số phần tử hiện có để GridView tạo các ô tương ứng.
     */
    @Override
    public int getCount() {
        return places.size();
    }

    /**
     * Trả về địa điểm tại vị trí được yêu cầu trong danh sách của adapter.
     */
    @Override
    public Place getItem(int position) {
        return places.get(position);
    }

    /**
     * Dùng vị trí trong danh sách làm mã nhận diện ô cho GridView.
     */
    @Override
    public long getItemId(int position) {
        return position;
    }

    /**
     * Tạo hoặc tái sử dụng thẻ địa điểm, gán nội dung và sự kiện nhấn, hủy ảnh cũ trước khi tải ảnh mới.
     */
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

        // Hủy ảnh cũ của view tái sử dụng trước khi tải ảnh mới hoặc xử lý URL trống,
        // kể cả yêu cầu đang chờ fit() đo kích thước.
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

    /**
     * Đổi giá trị null thành chuỗi rỗng để hiển thị văn bản an toàn.
     */
    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }

    private static class ViewHolder {
        ImageView imgPlaceThumbnail;
        TextView txtPlaceName, txtPlaceProvince, txtShortDescription;
        /**
         * Lưu tham chiếu các view con của thẻ để tái sử dụng khi gán dữ liệu.
         */
        ViewHolder(View convertView) {
            imgPlaceThumbnail = convertView.findViewById(R.id.imgPlaceThumbnail);
            txtPlaceName = convertView.findViewById(R.id.txtPlaceName);
            txtPlaceProvince = convertView.findViewById(R.id.txtPlaceProvince);
            txtShortDescription = convertView.findViewById(R.id.txtShortDescription);

        }
    }
}
