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
    /**
     * Khởi tạo adapter banner với callback mở địa điểm và Picasso tải ảnh.
     */
    public BannerPagerAdapter(PlaceGridAdapter.OnPlaceClickListener listener) {
        this.listener = listener;
        picasso = Picasso.get();
    }

    /**
     * Thay danh sách địa điểm nổi bật và thông báo banner cập nhật.
     */
    public void setData(List<Place> data) {
        places.clear();
        if (data != null) places.addAll(data);
        notifyDataSetChanged();
    }
    /**
     * Hủy toàn bộ yêu cầu tải ảnh mang thẻ riêng của adapter.
     */
    public void cancelPendingImages() { picasso.cancelTag(imageTag); }

    /**
     * Trả về số phần tử mà bộ chuyển trang có thể hiển thị.
     */
    @Override
    public int getItemCount() { return places.size(); }

    /**
     * Tạo một trang banner từ layout item_banner.
     */
    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_banner, parent, false));
    }
    /**
     * Gán tên, mô tả và ảnh cho banner; hủy ảnh cũ rồi đăng ký thao tác nhấn vào địa điểm.
     */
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
    /**
     * Hủy yêu cầu tải ảnh và gỡ sự kiện nhấn trước khi ô được tái sử dụng.
     */
    @Override
    public void onViewRecycled(@NonNull Holder h) {
        picasso.cancelRequest(h.imgBanner);
        h.itemView.setOnClickListener(null);
        super.onViewRecycled(h);
    }
    static class Holder extends RecyclerView.ViewHolder {
        final ImageView imgBanner;
        final TextView txtBannerTitle, txtBannerDescription;
        /**
         * Liên kết các view con của một trang để adapter gán dữ liệu và tải ảnh.
         */
        Holder(View view) {
            super(view);
            imgBanner = view.findViewById(R.id.imgBanner);
            txtBannerTitle = view.findViewById(R.id.txtBannerTitle);
            txtBannerDescription = view.findViewById(R.id.txtBannerDescription);
        }
    }
}
