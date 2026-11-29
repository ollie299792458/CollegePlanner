package com.ollieapps.collegeplanner.Activities.Fragments.Homework;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ollieapps.collegeplanner.Activities.MainActivity;
import com.ollieapps.collegeplanner.R;

public class HomeworkFragment extends Fragment {
    public static HomeworkFragment newInstance(int sectionNumber) {
        return new HomeworkFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_homework, container, false);
        if (savedInstanceState == null) {
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.homework_listview_frame, new HomeworkListViewFragment())
                    .commit();
        }
        return rootView;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MainActivity) {
            ((MainActivity) context).onSectionAttached(2);
        }
    }
}
