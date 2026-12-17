package com.example.projectviettravel.adapter;
import com.example.projectviettravel.data.model.PlaceImage;
import java.util.List;
public class ImageViewerPagerAdapter extends GalleryPagerAdapter {
    /**
     * Khởi tạo adapter ảnh ở chế độ toàn màn hình, không đăng ký thao tác nhấn vào ảnh.
     */
    public ImageViewerPagerAdapter(List<PlaceImage> images) {
        super(images, null, true);
    }
}
