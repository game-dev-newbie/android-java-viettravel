package com.example.projectviettravel;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.projectviettravel.data.local.*;
import com.example.projectviettravel.data.mapper.FavoriteMapper;
import com.example.projectviettravel.data.model.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class FavoriteStorageTest {
    @Test public void savesWithoutDuplicatesAndSurvivesReopen() {
        android.content.Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String dbName = "favorite-storage-test.db";
        context.deleteDatabase(dbName);
        try {
            Place place = new Place(); place.setId("test"); place.setName("Test"); place.setLatitude(null);
            try (DatabaseHelper helper = new DatabaseHelper(context, dbName)) {
                FavoriteDAO dao = new FavoriteDAO(helper);
                dao.insert(FavoriteMapper.fromPlace(place)); dao.insert(FavoriteMapper.fromPlace(place));
                assertTrue(dao.exists("test")); assertEquals(1, dao.getAll().size());
                assertNull(dao.getAll().get(0).getLatitude());
            }
            try (DatabaseHelper helper = new DatabaseHelper(context, dbName)) {
                FavoriteDAO dao = new FavoriteDAO(helper);
                assertTrue(dao.exists("test")); assertEquals("Test", dao.getAll().get(0).getName());
                dao.delete("test"); assertFalse(dao.exists("test")); assertTrue(dao.getAll().isEmpty());
            }
        } finally { context.deleteDatabase(dbName); }
    }
}
