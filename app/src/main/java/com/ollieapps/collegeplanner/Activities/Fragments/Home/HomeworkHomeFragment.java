package com.ollieapps.collegeplanner.Activities.Fragments.Home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ollieapps.collegeplanner.Activities.MainActivity;
import com.ollieapps.collegeplanner.R;

public class HomeworkHomeFragment extends Fragment {
    public static HomeworkHomeFragment newInstance(int sectionNumber) {
        return new HomeworkHomeFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_home_homework, container, false);
        View titleView = rootView.findViewById(R.id.homework_home_title);
        titleView.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).onClickHomeHomeworkTitle(v);
            }
        });
        if (savedInstanceState == null) {
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.homework_home_listview_frame, new HomeworkHomeListViewFragment())
                    .commit();
        }
        return rootView;
    }
}
