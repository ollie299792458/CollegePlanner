package com.ollieapps.collegeplanner.Activities.Fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import com.ollieapps.collegeplanner.R;

public class NavigationDrawerFragment extends Fragment {
    private static final String PREFS_NAME = "navigation_drawer_prefs";
    private static final String PREF_USER_LEARNED_DRAWER = "navigation_drawer_learned";
    private static final String STATE_SELECTED_POSITION = "selected_navigation_drawer_position";

    private NavigationDrawerCallbacks mCallbacks;
    private int mCurrentSelectedPosition = 0;
    private DrawerLayout mDrawerLayout;
    private ListView mDrawerListView;
    private ActionBarDrawerToggle mDrawerToggle;
    private View mFragmentContainerView;
    private boolean mFromSavedInstanceState;
    private boolean mUserLearnedDrawer;

    public interface NavigationDrawerCallbacks {
        void onNavigationDrawerItemSelected(int position);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sp = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.mUserLearnedDrawer = sp.getBoolean(PREF_USER_LEARNED_DRAWER, false);
        if (savedInstanceState != null) {
            this.mCurrentSelectedPosition = savedInstanceState.getInt(STATE_SELECTED_POSITION, 0);
            this.mFromSavedInstanceState = true;
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        this.mDrawerListView = (ListView) inflater.inflate(R.layout.fragment_navigation_drawer, container, false);
        this.mDrawerListView.setOnItemClickListener((parent, view, position, id) -> selectItem(position));
        this.mDrawerListView.setAdapter(new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_activated_1,
                android.R.id.text1,
                new String[]{
                        getString(R.string.title_section1),
                        getString(R.string.title_section2),
                        getString(R.string.title_section3)
                }));
        this.mDrawerListView.setItemChecked(this.mCurrentSelectedPosition, true);

        ViewCompat.setOnApplyWindowInsetsListener(this.mDrawerListView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(insets.left, insets.top, 0, insets.bottom);
            return windowInsets;
        });

        return this.mDrawerListView;
    }

    public boolean isDrawerOpen() {
        return this.mDrawerLayout != null && this.mFragmentContainerView != null
                && this.mDrawerLayout.isDrawerOpen(this.mFragmentContainerView);
    }

    public void closeDrawer() {
        if (this.mDrawerLayout != null && this.mFragmentContainerView != null) {
            this.mDrawerLayout.closeDrawer(this.mFragmentContainerView);
        }
    }

    public void setUp(int fragmentId, DrawerLayout drawerLayout, Toolbar toolbar,
                      @Nullable DrawerLayout.DrawerListener extraListener) {
        this.mFragmentContainerView = requireActivity().findViewById(fragmentId);
        this.mDrawerLayout = drawerLayout;
        this.mDrawerLayout.setDrawerShadow(R.drawable.drawer_shadow, GravityCompat.START);

        this.mDrawerToggle = new ActionBarDrawerToggle(
                requireActivity(),
                this.mDrawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close) {
            @Override
            public void onDrawerClosed(View drawerView) {
                super.onDrawerClosed(drawerView);
                if (isAdded()) {
                    requireActivity().invalidateOptionsMenu();
                }
            }

            @Override
            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
                if (isAdded()) {
                    if (!mUserLearnedDrawer) {
                        mUserLearnedDrawer = true;
                        SharedPreferences sp = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                        sp.edit().putBoolean(PREF_USER_LEARNED_DRAWER, true).apply();
                    }
                    requireActivity().invalidateOptionsMenu();
                }
            }
        };

        this.mDrawerLayout.addDrawerListener(this.mDrawerToggle);
        if (extraListener != null) {
            this.mDrawerLayout.addDrawerListener(extraListener);
        }
        this.mDrawerLayout.post(() -> mDrawerToggle.syncState());

        if (!this.mFromSavedInstanceState) {
            selectItem(this.mCurrentSelectedPosition);
            if (!this.mUserLearnedDrawer) {
                this.mDrawerLayout.openDrawer(this.mFragmentContainerView);
            }
        }
    }

    public void selectItem(int position) {
        this.mCurrentSelectedPosition = position;
        if (this.mDrawerListView != null) {
            this.mDrawerListView.setItemChecked(position, true);
        }
        if (this.mDrawerLayout != null && this.mFragmentContainerView != null) {
            this.mDrawerLayout.closeDrawer(this.mFragmentContainerView);
        }
        if (this.mCallbacks != null) {
            this.mCallbacks.onNavigationDrawerItemSelected(position);
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof NavigationDrawerCallbacks) {
            this.mCallbacks = (NavigationDrawerCallbacks) context;
        } else {
            throw new ClassCastException(context + " must implement NavigationDrawerCallbacks");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        this.mCallbacks = null;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SELECTED_POSITION, this.mCurrentSelectedPosition);
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (this.mDrawerToggle != null) {
            this.mDrawerToggle.onConfigurationChanged(newConfig);
        }
    }
}
