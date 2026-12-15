package com.example.projectviettravel;

import android.os.SystemClock;
import android.view.View;
import android.widget.GridView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.viewpager2.widget.ViewPager2;
import com.example.projectviettravel.ui.main.MainActivity;
import com.example.projectviettravel.ui.explore.ExploreFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class HomeNavigationTest {
    @Test public void switchingTabsPreservesHomeAndRestoresExploreCategory() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                Fragment home = activity.getSupportFragmentManager().findFragmentByTag(Integer.toString(R.id.nav_home));
                View originalView = home.requireView();
                activity.openExplore("beach");
                ExploreFragment explore = (ExploreFragment) activity.getSupportFragmentManager().findFragmentByTag(Integer.toString(R.id.nav_explore));
                assertEquals("beach", explore.getSelectedCategoryId());
                assertTrue(home.isHidden());
                assertEquals(Lifecycle.State.STARTED, home.getLifecycle().getCurrentState());
                ((BottomNavigationView) activity.findViewById(R.id.bottomNavigation)).setSelectedItemId(R.id.nav_home);
                assertSame(originalView, home.requireView());
                assertEquals(Lifecycle.State.RESUMED, home.getLifecycle().getCurrentState());
                activity.openExplore("history");
                assertEquals("history", explore.getSelectedCategoryId());
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                assertEquals(R.id.nav_explore, ((BottomNavigationView) activity.findViewById(R.id.bottomNavigation)).getSelectedItemId());
                ExploreFragment explore = (ExploreFragment) activity.getSupportFragmentManager().findFragmentByTag(Integer.toString(R.id.nav_explore));
                assertEquals("history", explore.getSelectedCategoryId());
            });
        }
    }

    @Test public void liveHomeRendersThreeFourCardSectionsAndPausesBannerOffscreen() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            AtomicBoolean ready = new AtomicBoolean();
            long deadline = SystemClock.uptimeMillis() + 60000;
            while (!ready.get() && SystemClock.uptimeMillis() < deadline) {
                scenario.onActivity(activity -> {
                    GridView grid = activity.findViewById(R.id.sectionHomeBeach).findViewById(R.id.gridCategoryPlaces);
                    ViewPager2 pager = activity.findViewById(R.id.bannerViewPager);
                    ready.set(grid.getAdapter().getCount() == 4 && pager.getAdapter().getItemCount() > 1);
                });
                if (!ready.get()) SystemClock.sleep(500);
            }
            assertTrue("Live API did not supply Home data within 60 seconds", ready.get());
            AtomicInteger initialPage = new AtomicInteger();
            scenario.onActivity(activity -> {
                for (int id : new int[]{R.id.sectionHomeNature, R.id.sectionHomeHistory, R.id.sectionHomeBeach}) {
                    View section = activity.findViewById(id);
                    assertEquals(View.VISIBLE, section.getVisibility());
                    GridView grid = section.findViewById(R.id.gridCategoryPlaces);
                    assertEquals(4, grid.getAdapter().getCount());
                }
                ViewPager2 pager = activity.findViewById(R.id.bannerViewPager);
                assertEquals(pager.getAdapter().getItemCount(), ((android.view.ViewGroup) activity.findViewById(R.id.bannerIndicator)).getChildCount());
                activity.openExplore("nature");
                initialPage.set(pager.getCurrentItem());
            });
            SystemClock.sleep(3600);
            scenario.onActivity(activity -> {
                ViewPager2 pager = activity.findViewById(R.id.bannerViewPager);
                assertEquals(initialPage.get(), pager.getCurrentItem());
                ((BottomNavigationView) activity.findViewById(R.id.bottomNavigation)).setSelectedItemId(R.id.nav_home);
            });
            SystemClock.sleep(3600);
            scenario.onActivity(activity -> {
                ViewPager2 pager = activity.findViewById(R.id.bannerViewPager);
                assertNotEquals(initialPage.get(), pager.getCurrentItem());
                android.view.ViewGroup indicators = activity.findViewById(R.id.bannerIndicator);
                for (int i = 0; i < indicators.getChildCount(); i++) {
                    assertTrue(indicators.getChildAt(i).getWidth() > 0);
                    assertTrue(indicators.getChildAt(i).getHeight() > 0);
                }
            });
            scenario.moveToState(Lifecycle.State.CREATED);
            scenario.onActivity(activity -> initialPage.set(((ViewPager2) activity.findViewById(R.id.bannerViewPager)).getCurrentItem()));
            SystemClock.sleep(3600);
            scenario.onActivity(activity -> assertEquals(initialPage.get(),
                    ((ViewPager2) activity.findViewById(R.id.bannerViewPager)).getCurrentItem()));
            scenario.moveToState(Lifecycle.State.RESUMED);
            SystemClock.sleep(3600);
            scenario.onActivity(activity -> assertNotEquals(initialPage.get(),
                    ((ViewPager2) activity.findViewById(R.id.bannerViewPager)).getCurrentItem()));
            java.util.concurrent.atomic.AtomicReference<String> placeId = new java.util.concurrent.atomic.AtomicReference<>();
            scenario.onActivity(activity -> {
                GridView grid = activity.findViewById(R.id.sectionHomeNature).findViewById(R.id.gridCategoryPlaces);
                placeId.set(((com.example.projectviettravel.data.model.Place) grid.getAdapter().getItem(0)).getId());
                assertEquals(4, grid.getChildCount());
                grid.getChildAt(0).performClick();
            });
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                android.app.Activity resumed = androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED).iterator().next();
                assertTrue(resumed instanceof com.example.projectviettravel.ui.detail.PlaceDetailActivity);
                assertEquals(placeId.get(), ((com.example.projectviettravel.ui.detail.PlaceDetailActivity) resumed).getPlaceId());
                resumed.finish();
            });
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(activity -> activity.findViewById(R.id.btnOpenSearch).performClick());
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                android.app.Activity resumed = androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED).iterator().next();
                assertTrue(resumed instanceof com.example.projectviettravel.ui.search.SearchActivity);
                resumed.finish();
            });
        }
    }
}
