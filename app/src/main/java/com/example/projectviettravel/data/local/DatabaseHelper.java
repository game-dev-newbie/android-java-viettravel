package com.example.projectviettravel.data.local;
import android.content.Context;
import android.database.sqlite.*;
public class DatabaseHelper extends SQLiteOpenHelper {
    /**
     * Khởi tạo bộ quản lý SQLite với tên cơ sở dữ liệu mặc định viettravel.db.
     */
    public DatabaseHelper(Context context) { this(context, "viettravel.db"); }
    /**
     * Khởi tạo bộ quản lý cơ sở dữ liệu SQLite phiên bản 1 với tên được chỉ định.
     */
    public DatabaseHelper(Context context, String name) {
        super(context.getApplicationContext(), name, null, 1);
    }
    /**
     * Tạo bảng favorite_places khi cơ sở dữ liệu được mở lần đầu, dùng mã địa điểm làm khóa chính.
     */
    @Override public void onCreate(SQLiteDatabase db) {
        String favoriteSQL = "CREATE TABLE favorite_places (" +
                "place_id TEXT PRIMARY KEY NOT NULL," +
                " name TEXT," +
                " province TEXT," +
                " thumbnail_url TEXT," +
                " short_description TEXT," +
                " latitude REAL," +
                " longitude REAL," +
                " saved_at INTEGER NOT NULL)";
        db.execSQL(favoriteSQL);
    }
    /**
     * Báo lỗi khi cần nâng phiên bản cơ sở dữ liệu vì hiện chưa có quy tắc chuyển đổi dữ liệu.
     */
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Database migration required");
    }
}
