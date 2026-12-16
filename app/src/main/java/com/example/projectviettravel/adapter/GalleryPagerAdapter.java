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
    public GalleryPagerAdapter(List<PlaceImage> images, IntConsumer click) {
        this(images, click, false);
    }
    protected GalleryPagerAdapter(List<PlaceImage> images, IntConsumer click, boolean fullscreen) {
        this.images = new ArrayList<>(images);
        this.click = click;
        this.fullscreen = fullscreen;
        picasso = Picasso.get();
    }
    @Override
    public int getItemCount() { return images.size(); }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater
                .from(parent.getContext())
                .inflate(fullscreen ? R.layout.item_viewer_image : R.layout.item_gallery_image, parent, false)
                , fullscreen);
    }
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
    @Override
    public void onViewRecycled(@NonNull Holder holder) {
        picasso.cancelRequest(holder.image);
        holder.itemView.setOnClickListener(null);
    }
    public void dispose() { picasso.cancelTag(tag); }
    static class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView txtImageCaption;
        Holder(View view, boolean fullscreen) {
            super(view);
            image = view.findViewById(fullscreen ? R.id.imgFullscreen : R.id.imgGallery);
            txtImageCaption = fullscreen ? null : view.findViewById(R.id.txtImageCaption);
        }
    }
}
