package com.example.projectviettravel.data.local;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.projectviettravel.data.model.FavoritePlace;
import java.util.*;
public class FavoriteDAO {
    private final DatabaseHelper helper;
    public FavoriteDAO(DatabaseHelper helper) { this.helper = helper; }
    public void insert(FavoritePlace place) {
        if (place == null
                || place.getPlaceId() == null
                || place.getPlaceId().trim().isEmpty())
            throw new IllegalArgumentException("Thiếu place_id");

        ContentValues values = new ContentValues();

        values.put("place_id", place.getPlaceId());
        values.put("name", place.getName());
        values.put("province", place.getProvince());
        values.put("thumbnail_url", place.getThumbnailUrl());
        values.put("short_description", place.getShortDescription());
        values.put("latitude", place.getLatitude());
        values.put("longitude", place.getLongitude());
        values.put("saved_at", place.getSavedAt());

        SQLiteDatabase db = helper.getWritableDatabase();

        if (db.insertWithOnConflict(
                "favorite_places",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE) == -1
                && !exists(place.getPlaceId()))
            throw new IllegalStateException("Không thể lưu dòng mới vào bảng");
    }
    public void delete(String id) {
        helper.getWritableDatabase().delete(
                "favorite_places",
                "place_id=?",
                new String[]{id});
    }
    public boolean exists(String id) {
        if (id == null) return false;
        try (Cursor c = helper.getReadableDatabase().query(
                "favorite_places",
                new String[]{"place_id"},
                "place_id=?",
                new String[]{id},
                null,
                null,
                null,
                "1")) {
            return c.moveToFirst();
        }
    }
    public List<FavoritePlace> getAll() {
        List<FavoritePlace> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query(
                "favorite_places",
                null,
                null,
                null,
                null,
                null,
                "saved_at DESC, place_id ASC")) {
            while (c.moveToNext()) {
                FavoritePlace p = new FavoritePlace();

                p.setPlaceId(c.getString(c.getColumnIndexOrThrow("place_id")));
                p.setName(c.getString(c.getColumnIndexOrThrow("name")));
                p.setProvince(c.getString(c.getColumnIndexOrThrow("province")));
                p.setThumbnailUrl(c.getString(c.getColumnIndexOrThrow("thumbnail_url")));
                p.setShortDescription(c.getString(c.getColumnIndexOrThrow("short_description")));
                int lat = c.getColumnIndexOrThrow("latitude"),
                        lon = c.getColumnIndexOrThrow("longitude");
                p.setLatitude(c.isNull(lat) ? null : c.getDouble(lat));
                p.setLongitude(c.isNull(lon) ? null : c.getDouble(lon));
                p.setSavedAt(c.getLong(c.getColumnIndexOrThrow("saved_at")));

                result.add(p);
            }
        }
        return result;
    }
}
