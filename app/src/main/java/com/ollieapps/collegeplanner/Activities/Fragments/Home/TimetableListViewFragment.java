package com.ollieapps.collegeplanner.Activities.Fragments.Home;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ollieapps.collegeplanner.Activities.LessonAddActivity;
import com.ollieapps.collegeplanner.Adapters.TimetableListAdapter;
import com.ollieapps.collegeplanner.Backend.Date;
import com.ollieapps.collegeplanner.Backend.TimetableDataSource;
import com.ollieapps.collegeplanner.Backend.TimetableItem;
import com.ollieapps.collegeplanner.R;
import java.util.ArrayList;

public class TimetableListViewFragment extends Fragment {
    private final ArrayList<TimetableItem> todaysItems = new ArrayList<>();
    private TimetableListAdapter adapter;

    public static TimetableListViewFragment newInstance(int sectionNumber) {
        return new TimetableListViewFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_timetable_listview, container, false);
        ListView listView = rootView.findViewById(R.id.timetable_listview);
        this.adapter = new TimetableListAdapter(requireActivity(), this.todaysItems);
        listView.setAdapter(this.adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Date date = new Date();
            int day = date.getDateInt(requireContext());
            int dayOffset = day - 2;
            if (dayOffset < 0 || dayOffset > 4) {
                return;
            }
            Intent intent = new Intent(requireActivity(), LessonAddActivity.class);
            intent.putExtra("EXTRA_POSITION", Integer.toString((position * 5) + dayOffset));
            intent.putExtra("EXTRA_SECTION", 1);
            startActivity(intent);
        });
        return rootView;
    }

    @Override
    public void onResume() {
        super.onResume();
        this.todaysItems.clear();
        this.todaysItems.addAll(getTodaysTimetable(requireContext()));
        if (this.adapter != null) {
            this.adapter.notifyDataSetChanged();
        }
    }

    public static ArrayList<TimetableItem> getTodaysTimetable(Context context) {
        Date date = new Date();
        TimetableDataSource tds = new TimetableDataSource(context);
        tds.open();
        tds.ensureInitialized();
        ArrayList<TimetableItem> timetable = tds.getAllTimetableItems();
        tds.close();

        ArrayList<TimetableItem> todaysTimetable = new ArrayList<>(5);
        int begin = date.getDateInt(context) - 2;
        if (begin >= 0 && begin < 5) {
            for (int i = 0; i < 5; i++) {
                int index = (i * 5) + begin;
                if (index < timetable.size()) {
                    todaysTimetable.add(timetable.get(index));
                }
            }
        }
        return todaysTimetable;
    }
}
