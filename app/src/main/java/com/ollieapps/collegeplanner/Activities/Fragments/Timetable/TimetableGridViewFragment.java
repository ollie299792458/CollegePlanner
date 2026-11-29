package com.ollieapps.collegeplanner.Activities.Fragments.Timetable;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ollieapps.collegeplanner.Activities.LessonAddActivity;
import com.ollieapps.collegeplanner.Adapters.GridAdapter;
import com.ollieapps.collegeplanner.R;

public class TimetableGridViewFragment extends Fragment {
    private GridAdapter gridAdapter;

    public static TimetableGridViewFragment newInstance(int sectionNumber) {
        return new TimetableGridViewFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_timetable_gridview, container, false);
        GridView gridView = rootView.findViewById(R.id.timetable_grid);
        this.gridAdapter = new GridAdapter(requireContext());
        gridView.setAdapter(this.gridAdapter);
        gridView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(requireActivity(), LessonAddActivity.class);
            intent.putExtra("EXTRA_POSITION", Integer.toString(position));
            intent.putExtra("EXTRA_SECTION", 3);
            startActivity(intent);
        });
        return rootView;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (this.gridAdapter != null) {
            this.gridAdapter.reload();
        }
    }
}
