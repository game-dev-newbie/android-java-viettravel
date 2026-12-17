package com.example.projectviettravel.adapter;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.projectviettravel.R;
import com.example.projectviettravel.data.model.PlaceImage;
import com.squareup.picasso.*;
import java.util.*;
import java.util.function.IntConsumer;

public class GalleryPagerAdapter extends RecyclerView.Adapter<GalleryPagerAdapter.Holder> {
    private final List<PlaceImage> images;
    private final IntConsumer click;
    private final boolean fullscreen;
    private final Object tag = new Object();
    private final Picasso picasso;
    /**
     * Khởi tạo thư viện ảnh ở chế độ thông thường với callback khi người dùng nhấn vào ảnh.
     */
    public GalleryPagerAdapter(List<PlaceImage> images, IntConsumer click) {
        this(images, click, false);
    }
    /**
     * Sao chép danh sách ảnh, lưu callback nhấn và chế độ hiển thị của thư viện ảnh.
     */
    protected GalleryPagerAdapter(List<PlaceImage> images, IntConsumer click, boolean fullscreen) {
        this.images = new ArrayList<>(images);
        this.click = click;
        this.fullscreen = fullscreen;
        picasso = Picasso.get();
    }
    /**
     * Trả về số phần tử mà bộ chuyển trang có thể hiển thị.
     */
    @Override
    public int getItemCount() { return images.size(); }

    /**
     * Tạo trang ảnh bằng layout thư viện hoặc toàn màn hình tùy chế độ.
     */
    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater
                .from(parent.getContext())
                .inflate(fullscreen ? R.layout.item_viewer_image : R.layout.item_gallery_image, parent, false)
                , fullscreen);
    }
    /**
     * Tải ảnh với kiểu căn phù hợp, cập nhật chú thích và đăng ký callback nhấn; hủy ảnh cũ trước khi gán lại.
     */
    @Override public void onBindViewHolder(@NonNull Holder h, int position) {
        PlaceImage image = images.get(position);
        picasso.cancelRequest(h.image);

        h.image.setImageResource(R.drawable.ic_placeholder);
        h.image.setContentDescription(image.getCaption());
        if (image.getUrl() != null && !image.getUrl().trim().isEmpty()) {
            RequestCreator request = picasso
                    .load(image.getUrl().trim())
                    .tag(tag)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .fit();
            if (fullscreen) request.centerInside();
            else request.centerCrop();

            request.into(h.image);
        }
        if (h.txtImageCaption != null) {
            h.txtImageCaption.setText(image.getCaption());
            h.txtImageCaption.setVisibility(
                    image.getCaption() == null || image.getCaption().trim().isEmpty()
                            ? View.GONE
                            : View.VISIBLE);
        }
        h.itemView.setOnClickListener(v -> { if (click != null) click.accept(position); });
    }
    /**
     * Hủy yêu cầu tải ảnh và gỡ sự kiện nhấn trước khi ô được tái sử dụng.
     */
    @Override
    public void onViewRecycled(@NonNull Holder holder) {
        picasso.cancelRequest(holder.image);
        holder.itemView.setOnClickListener(null);
    }
    /**
     * Hủy toàn bộ yêu cầu tải ảnh của adapter khi giao diện không còn sử dụng.
     */
    public void dispose() { picasso.cancelTag(tag); }
    static class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView txtImageCaption;
        /**
         * Liên kết các view con của một trang để adapter gán dữ liệu và tải ảnh.
         */
        Holder(View view, boolean fullscreen) {
            super(view);
            image = view.findViewById(fullscreen ? R.id.imgFullscreen : R.id.imgGallery);
            txtImageCaption = fullscreen ? null : view.findViewById(R.id.txtImageCaption);
        }
    }
}
