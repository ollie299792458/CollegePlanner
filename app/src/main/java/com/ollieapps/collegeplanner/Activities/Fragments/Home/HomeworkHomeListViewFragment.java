package com.ollieapps.collegeplanner.Activities.Fragments.Home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ollieapps.collegeplanner.Activities.HomeworkAddActivity;
import com.ollieapps.collegeplanner.Adapters.HomeworkListAdapter;
import com.ollieapps.collegeplanner.Backend.HomeworkDataSource;
import com.ollieapps.collegeplanner.Backend.HomeworkItem;
import com.ollieapps.collegeplanner.R;
import java.util.ArrayList;

public class HomeworkHomeListViewFragment extends Fragment {
    private final ArrayList<HomeworkItem> items = new ArrayList<>();
    private HomeworkListAdapter adapter;

    public static HomeworkHomeListViewFragment newInstance(int sectionNumber) {
        return new HomeworkHomeListViewFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_home_homework_listview, container, false);
        ListView listView = rootView.findViewById(R.id.homework_home_listview);
        this.adapter = new HomeworkListAdapter(requireActivity(), this.items);
        listView.setAdapter(this.adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= this.items.size()) {
                return;
            }
            HomeworkItem clicked = this.items.get(position);
            Intent intent = new Intent(requireActivity(), HomeworkAddActivity.class);
            intent.putExtra("EXTRA_POSITION", Integer.toString(position));
            intent.putExtra(HomeworkAddActivity.EXTRA_ID, Long.toString(clicked.getId()));
            startActivity(intent);
        });
        return rootView;
    }

    @Override
    public void onResume() {
        super.onResume();
        reloadHomework();
    }

    private void reloadHomework() {
        HomeworkDataSource hds = new HomeworkDataSource(requireContext());
        hds.open();
        ArrayList<HomeworkItem> fresh = hds.getAllHomeworkItems();
        hds.close();
        this.items.clear();
        this.items.addAll(fresh);
        if (this.adapter != null) {
            this.adapter.notifyDataSetChanged();
        }
    }
}
