package com.ollieapps.collegeplanner.Activities.Fragments.Timetable;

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

public class TimetableTableFragment extends Fragment {
    public static TimetableTableFragment newInstance(int sectionNumber) {
        return new TimetableTableFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_timetable, container, false);
        if (savedInstanceState == null) {
            FragmentManager fragmentManager = getChildFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.timetable_table_title_frame, new TimetableTitleFragment())
                    .replace(R.id.timetable_table_table_frame, new TimetableGridViewFragment())
                    .commit();
        }
        return rootView;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MainActivity) {
            ((MainActivity) context).onSectionAttached(3);
        }
    }
}
