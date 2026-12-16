package com.example.projectviettravel.data.local;
import android.content.Context;
import android.database.sqlite.*;
public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) { this(context, "viettravel.db"); }
    public DatabaseHelper(Context context, String name) {
        super(context.getApplicationContext(), name, null, 1);
    }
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
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Database migration required");
    }
}
