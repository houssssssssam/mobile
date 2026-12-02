package com.hybridfit.app.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.hybridfit.app.R;
import com.hybridfit.app.databinding.ActivityMainBinding;
import com.hybridfit.app.fragments.HomeFragment;
import com.hybridfit.app.fragments.LibraryFragment;
import com.hybridfit.app.fragments.ProfileFragment;
import com.hybridfit.app.fragments.StatsFragment;
import com.hybridfit.app.fragments.WorkoutsFragment;

/** Écran principal : porte la barre de navigation du bas et les 5 onglets. */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_TAB = "tab";

    private ActivityMainBinding binding;
    private int currentTab = R.id.nav_home;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState != null) currentTab = savedInstanceState.getInt(KEY_TAB, R.id.nav_home);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        binding.bottomNav.setSelectedItemId(currentTab);
        showTab(currentTab);

        askNotificationPermission();
    }

    /** Permet aux fragments de changer d'onglet (raccourcis de l'accueil). */
    public void selectTab(int menuId) {
        binding.bottomNav.setSelectedItemId(menuId);
    }

    private void showTab(int menuId) {
        currentTab = menuId;
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction tx = fm.beginTransaction();
        String tag = "tab_" + menuId;
        for (Fragment f : fm.getFragments()) {
            if (f.getTag() != null && f.getTag().startsWith("tab_") && !tag.equals(f.getTag())) tx.hide(f);
        }
        Fragment target = fm.findFragmentByTag(tag);
        if (target == null) {
            tx.add(R.id.fragment_container, createFragment(menuId), tag);
        } else {
            tx.show(target);
        }
        tx.setReorderingAllowed(true).commit();
    }

    private Fragment createFragment(int menuId) {
        if (menuId == R.id.nav_workouts) return new WorkoutsFragment();
        if (menuId == R.id.nav_library) return new LibraryFragment();
        if (menuId == R.id.nav_stats) return new StatsFragment();
        if (menuId == R.id.nav_profile) return new ProfileFragment();
        return new HomeFragment();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, currentTab);
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
