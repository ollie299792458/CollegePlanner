package com.ollieapps.collegeplanner.Activities.Fragments.Home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ollieapps.collegeplanner.Activities.MainActivity;
import com.ollieapps.collegeplanner.Backend.Date;
import com.ollieapps.collegeplanner.R;

public class TimetableHomeTitleFragment extends Fragment {
    public static TimetableHomeTitleFragment newInstance(int sectionNumber) {
        return new TimetableHomeTitleFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_timetable_title_home, container, false);
        TextView textView = rootView.findViewById(R.id.timetable_title);
        Date date = new Date();
        textView.setText(date.getDayLong(requireContext()));
        textView.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).onClickHomeTimetableTitle(v);
            }
        });
        return rootView;
    }
}
