package com.ollieapps.collegeplanner.Activities.Fragments.Home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.ollieapps.collegeplanner.R;

public class TimetableListFragment extends Fragment {
    public static TimetableListFragment newInstance(int sectionNumber) {
        return new TimetableListFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_timetable_list, container, false);
        if (savedInstanceState == null) {
            FragmentManager fragmentManager = getChildFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.timetable_list_title_frame, new TimetableHomeTitleFragment())
                    .replace(R.id.timetable_list_list_frame, new TimetableListViewFragment())
                    .commit();
        }
        return rootView;
    }
}
