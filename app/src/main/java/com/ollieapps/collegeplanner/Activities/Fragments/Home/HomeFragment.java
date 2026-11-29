package com.ollieapps.collegeplanner.Activities.Fragments.Home;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.ollieapps.collegeplanner.Activities.MainActivity;
import com.ollieapps.collegeplanner.R;

public class HomeFragment extends Fragment {
    public static HomeFragment newInstance(int sectionNumber) {
        return new HomeFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_home, container, false);
        if (savedInstanceState == null) {
            FragmentManager fragmentManager = getChildFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.home_timetable_frame, new TimetableListFragment())
                    .replace(R.id.home_homework_frame, new HomeworkHomeFragment())
                    .commit();
        }
        return rootView;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MainActivity) {
            ((MainActivity) context).onSectionAttached(1);
        }
    }
}
