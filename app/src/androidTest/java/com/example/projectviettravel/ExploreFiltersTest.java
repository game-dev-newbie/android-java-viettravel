package com.example.projectviettravel;

import android.os.SystemClock;
import android.widget.Spinner;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.projectviettravel.ui.main.MainActivity;
import com.example.projectviettravel.ui.explore.*;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ExploreFiltersTest {
    @Test public void liveDropdownsKeepDraftAcrossTabsAndRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(a -> a.openExplore("beach"));
            AtomicBoolean ready = new AtomicBoolean();
            long deadline = SystemClock.uptimeMillis() + 60000;
            while (!ready.get() && SystemClock.uptimeMillis() < deadline) {
                scenario.onActivity(a -> {
                    Spinner categories = a.findViewById(R.id.spinnerCategory);
                    Spinner provinces = a.findViewById(R.id.spinnerProvince);
                    ready.set(categories.isEnabled() && provinces.isEnabled()
                            && categories.getCount() > 1 && provinces.getCount() > 1);
                });
                if (!ready.get()) SystemClock.sleep(500);
            }
            assertTrue("Live filter APIs did not load within 60 seconds", ready.get());
            AtomicReference<String> province = new AtomicReference<>();
            scenario.onActivity(a -> {
                ExploreFragment fragment = (ExploreFragment) a.getSupportFragmentManager().findFragmentByTag(Integer.toString(R.id.nav_explore));
                ExploreViewModel model = new ViewModelProvider(fragment).get(ExploreViewModel.class);
                assertEquals("beach", model.getCategoryId());
                assertEquals("Biển đảo", ((Spinner) a.findViewById(R.id.spinnerCategory)).getSelectedItem());
                Spinner dropdown = a.findViewById(R.id.spinnerProvince);
                province.set((String) dropdown.getItemAtPosition(1));
                dropdown.setSelection(1);
                ((SwitchMaterial) a.findViewById(R.id.switchFeatured)).setChecked(true);
            });
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a -> {
                BottomNavigationView nav = a.findViewById(R.id.bottomNavigation);
                nav.setSelectedItemId(R.id.nav_home);
                nav.setSelectedItemId(R.id.nav_explore);
                assertEquals(province.get(), ((Spinner) a.findViewById(R.id.spinnerProvince)).getSelectedItem());
            });
            scenario.recreate();
            scenario.onActivity(a -> {
                assertEquals("Biển đảo", ((Spinner) a.findViewById(R.id.spinnerCategory)).getSelectedItem());
                assertEquals(province.get(), ((Spinner) a.findViewById(R.id.spinnerProvince)).getSelectedItem());
                assertTrue(((SwitchMaterial) a.findViewById(R.id.switchFeatured)).isChecked());
                ((Spinner) a.findViewById(R.id.spinnerCategory)).setSelection(0);
                ((Spinner) a.findViewById(R.id.spinnerProvince)).setSelection(0);
                ((SwitchMaterial) a.findViewById(R.id.switchFeatured)).setChecked(false);
            });
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(a -> {
                ExploreFragment fragment = (ExploreFragment) a.getSupportFragmentManager().findFragmentByTag(Integer.toString(R.id.nav_explore));
                ExploreViewModel model = new ViewModelProvider(fragment).get(ExploreViewModel.class);
                assertNull(model.getCategoryId()); assertNull(model.getProvince()); assertNull(model.getFeatured());
            });
        }
    }
}
