package com.example.projectviettravel;

import android.app.Activity;
import android.content.*;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.*;
import androidx.viewpager2.widget.ViewPager2;
import com.example.projectviettravel.data.local.*;
import com.example.projectviettravel.data.model.*;
import com.example.projectviettravel.ui.main.MainActivity;
import com.example.projectviettravel.ui.explore.*;
import com.example.projectviettravel.ui.detail.*;
import com.example.projectviettravel.ui.search.*;
import com.example.projectviettravel.ui.imageviewer.ImageViewerActivity;
import com.example.projectviettravel.utils.UiState;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class FeatureFlowsTest {
    private Context context() { return InstrumentationRegistry.getInstrumentation().getTargetContext(); }
    private static <A extends Activity> void await(ActivityScenario<A> scenario, Predicate<A> check) {
        AtomicBoolean ready = new AtomicBoolean();
        long end = SystemClock.uptimeMillis() + 60000;
        while (!ready.get() && SystemClock.uptimeMillis() < end) {
            scenario.onActivity(a -> ready.set(check.test(a)));
            if (!ready.get()) SystemClock.sleep(200);
        }
        assertTrue("Expected UI state was not reached", ready.get());
    }
    private static ExploreViewModel explore(MainActivity activity) {
        return new ViewModelProvider(activity.getSupportFragmentManager().findFragmentByTag(Integer.toString(R.id.nav_explore))).get(ExploreViewModel.class);
    }
    @Test public void exploreApplyResetAndPaginationRestore() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(a -> a.openExplore("nature"));
            await(scenario, a -> explore(a).getPlacesState().getValue().getStatus() == UiState.Status.SUCCESS);
            scenario.onActivity(a -> {
                assertEquals(4, ((GridView) a.findViewById(R.id.gridExplorePlaces)).getAdapter().getCount());
                explore(a).setProvince("Quảng Ninh");
                assertFalse(explore(a).isLoading());
                a.findViewById(R.id.btnApplyFilter).performClick();
            });
            await(scenario, a -> explore(a).getPlacesState().getValue().getStatus() == UiState.Status.SUCCESS);
            scenario.onActivity(a -> {
                for (Place place : explore(a).getPlacesState().getValue().getData()) assertEquals("Quảng Ninh", place.getProvince());
                a.findViewById(R.id.btnResetFilter).performClick();
            });
            await(scenario, a -> explore(a).canNext());
            scenario.onActivity(a -> {
                assertNull(explore(a).getCategoryId()); assertNull(explore(a).getProvince());
                a.findViewById(R.id.btnNext).performClick();
            });
            await(scenario, a -> explore(a).getDisplayedPage() == 2 && !explore(a).isLoading());
            scenario.recreate();
            scenario.onActivity(a -> {
                assertEquals(2, explore(a).getDisplayedPage());
                a.findViewById(R.id.btnPrev).performClick();
            });
            await(scenario, a -> explore(a).getDisplayedPage() == 1 && !explore(a).isLoading());
        }
    }
    @Test public void detailGalleryViewerAndFavoritePersist() {
        FavoritePlace original = null;
        try (DatabaseHelper helper = new DatabaseHelper(context())) {
            FavoriteDAO dao = new FavoriteDAO(helper);
            for (FavoritePlace p : dao.getAll()) if ("place_001".equals(p.getPlaceId())) original = p;
            final boolean initiallyFavorite = original != null;
            try (ActivityScenario<PlaceDetailActivity> scenario = ActivityScenario.launch(
                    new Intent(context(), PlaceDetailActivity.class).putExtra("PLACE_ID", "place_001"))) {
                await(scenario, a -> a.findViewById(R.id.detailScrollView).getVisibility() == View.VISIBLE && a.findViewById(R.id.btnFavorite).isEnabled());
                scenario.onActivity(a -> {
                    assertEquals("Vịnh Hạ Long", ((TextView) a.findViewById(R.id.txtPlaceName)).getText().toString());
                    a.findViewById(R.id.btnFavorite).performClick();
                });
                await(scenario, a -> a.findViewById(R.id.btnFavorite).isEnabled()
                        && ((MaterialButton) a.findViewById(R.id.btnFavorite)).isChecked() != initiallyFavorite);
                assertEquals(!initiallyFavorite, dao.exists("place_001"));
                scenario.recreate();
                await(scenario, a -> a.findViewById(R.id.btnFavorite).isEnabled());
                scenario.onActivity(a -> {
                    assertEquals(!initiallyFavorite, ((MaterialButton) a.findViewById(R.id.btnFavorite)).isChecked());
                    ViewPager2 pager = a.findViewById(R.id.galleryViewPager);
                    assertTrue(pager.getAdapter().getItemCount() >= 2); pager.setCurrentItem(1, false);
                });
                InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                scenario.onActivity(a -> {
                    ViewPager2 pager = a.findViewById(R.id.galleryViewPager);
                    RecyclerView pages = (RecyclerView) pager.getChildAt(0);
                    assertNotNull(pages.findViewHolderForAdapterPosition(1));
                    pages.findViewHolderForAdapterPosition(1).itemView.performClick();
                });
                InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                    Activity resumed = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).iterator().next();
                    assertTrue(resumed instanceof ImageViewerActivity);
                    assertEquals(1, ((ViewPager2) resumed.findViewById(R.id.imageViewerPager)).getCurrentItem());
                    resumed.findViewById(R.id.btnCloseViewer).performClick();
                });
                InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                scenario.onActivity(a -> assertEquals(1, ((ViewPager2) a.findViewById(R.id.galleryViewPager)).getCurrentItem()));
            } finally {
                dao.delete("place_001");
                if (original != null) dao.insert(original);
            }
        }
    }
    @Test public void favoriteCardCanBeRemovedWithoutNetwork() {
        String id = "instrumented-" + java.util.UUID.randomUUID();
        try (DatabaseHelper helper = new DatabaseHelper(context())) {
            FavoriteDAO dao = new FavoriteDAO(helper);
            FavoritePlace place = new FavoritePlace(); place.setPlaceId(id); place.setName("Test favorite"); place.setSavedAt(System.currentTimeMillis());
            dao.insert(place);
            try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
                scenario.onActivity(a -> ((BottomNavigationView) a.findViewById(R.id.bottomNavigation)).setSelectedItemId(R.id.nav_favorite));
                await(scenario, a -> ((GridView) a.findViewById(R.id.gridFavoritePlaces)).getAdapter().getCount() > 0);
                scenario.onActivity(a -> {
                    GridView grid = a.findViewById(R.id.gridFavoritePlaces);
                    assertEquals(id, ((FavoritePlace) grid.getAdapter().getItem(0)).getPlaceId());
                    grid.getChildAt(0).findViewById(R.id.btnRemoveFavorite).performClick();
                });
                await(scenario, a -> {
                    GridView grid = a.findViewById(R.id.gridFavoritePlaces);
                    for (int i=0; i<grid.getAdapter().getCount(); i++)
                        if (id.equals(((FavoritePlace) grid.getAdapter().getItem(i)).getPlaceId())) return false;
                    return true;
                });
                assertFalse(dao.exists(id));
            } finally { dao.delete(id); }
        }
    }
    @Test public void searchFindsPlacesRestoresAndClears() {
        try (ActivityScenario<SearchActivity> scenario = ActivityScenario.launch(SearchActivity.class)) {
            scenario.onActivity(a -> ((EditText) a.findViewById(R.id.edtSearch)).setText("Hạ Long"));
            await(scenario, a -> new ViewModelProvider(a).get(SearchViewModel.class).getState().getValue().getStatus() == UiState.Status.SUCCESS);
            scenario.recreate();
            scenario.onActivity(a -> {
                assertEquals("Hạ Long", ((EditText) a.findViewById(R.id.edtSearch)).getText().toString());
                assertTrue(((GridView) a.findViewById(R.id.gridSearchResults)).getAdapter().getCount() > 0);
                a.findViewById(R.id.btnClearSearch).performClick();
                assertEquals(UiState.Status.IDLE, new ViewModelProvider(a).get(SearchViewModel.class).getState().getValue().getStatus());
                ((EditText) a.findViewById(R.id.edtSearch)).setText("zzzzkhongcodiadiemnay123");
            });
            await(scenario, a -> new ViewModelProvider(a).get(SearchViewModel.class).getState().getValue().getStatus() == UiState.Status.EMPTY);
        }
    }
    @Test public void missingPlaceShows404AndRetryKeepsId() {
        try (ActivityScenario<PlaceDetailActivity> scenario = ActivityScenario.launch(
                new Intent(context(), PlaceDetailActivity.class).putExtra("PLACE_ID", "place_999999"))) {
            await(scenario, a -> a.findViewById(R.id.detailErrorState).getVisibility() == View.VISIBLE);
            scenario.onActivity(a -> {
                View error = a.findViewById(R.id.detailErrorState);
                assertEquals("Địa điểm này không còn tồn tại.", ((TextView) error.findViewById(R.id.txtErrorMessage)).getText().toString());
                error.findViewById(R.id.btnRetry).performClick();
            });
            await(scenario, a -> a.findViewById(R.id.detailErrorState).getVisibility() == View.VISIBLE);
            scenario.onActivity(a -> assertEquals("place_999999", a.getPlaceId()));
        }
    }
    @Test public void invalidDetailAndEmptyViewerDoNotCrash() {
        try (ActivityScenario<PlaceDetailActivity> scenario = ActivityScenario.launch(new Intent(context(), PlaceDetailActivity.class))) {
            scenario.onActivity(a -> assertEquals(View.VISIBLE, a.findViewById(R.id.detailErrorState).getVisibility()));
        }
        try (ActivityScenario<ImageViewerActivity> scenario = ActivityScenario.launch(ImageViewerActivity.class)) {
            scenario.recreate();
            scenario.onActivity(a -> assertEquals("0 / 0", ((TextView) a.findViewById(R.id.txtImagePosition)).getText().toString()));
        }
    }
}
