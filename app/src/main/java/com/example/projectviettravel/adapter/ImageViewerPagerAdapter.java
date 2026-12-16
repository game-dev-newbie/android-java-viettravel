package com.example.projectviettravel.adapter;
import com.example.projectviettravel.data.model.PlaceImage;
import java.util.List;
public class ImageViewerPagerAdapter extends GalleryPagerAdapter {
    public ImageViewerPagerAdapter(List<PlaceImage> images) {
        super(images, null, true);
    }
}
