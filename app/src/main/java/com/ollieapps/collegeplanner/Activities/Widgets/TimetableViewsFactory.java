package com.ollieapps.collegeplanner.Activities.Widgets;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import com.ollieapps.collegeplanner.Activities.Fragments.Home.TimetableListViewFragment;
import com.ollieapps.collegeplanner.Backend.TimetableItem;
import com.ollieapps.collegeplanner.R;
import java.util.ArrayList;

public class TimetableViewsFactory implements RemoteViewsService.RemoteViewsFactory {
    private final Context context;
    private ArrayList<TimetableItem> items = new ArrayList<>();

    public TimetableViewsFactory(Context context, Intent intent) {
        this.context = context;
    }

    @Override
    public void onCreate() {
        this.items = TimetableListViewFragment.getTodaysTimetable(this.context);
    }

    @Override
    public void onDataSetChanged() {
        this.items = TimetableListViewFragment.getTodaysTimetable(this.context);
    }

    @Override
    public void onDestroy() {
        this.items.clear();
    }

    @Override
    public int getCount() {
        return this.items.size();
    }

    @Override
    public RemoteViews getViewAt(int position) {
        RemoteViews row = new RemoteViews(this.context.getPackageName(), R.layout.listitem_timetable_widget);
        if (position < 0 || position >= this.items.size()) {
            return row;
        }
        TimetableItem item = this.items.get(position);
        row.setTextViewText(R.id.homework_duedate, item.getSubject());
        row.setTextViewText(R.id.timetable_list_room, item.getRoom());
        row.setTextViewText(R.id.timetable_list_teacher, item.getTeacher());

        Intent fillInIntent = new Intent();
        Bundle extras = new Bundle();
        extras.putString("EXTRA_POSITION", Integer.toString(Math.max(0, item.getId() - 1)));
        fillInIntent.putExtras(extras);
        row.setOnClickFillInIntent(R.id.timetable_list_root, fillInIntent);
        return row;
    }

    @Override
    public RemoteViews getLoadingView() {
        return null;
    }

    @Override
    public int getViewTypeCount() {
        return 1;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public boolean hasStableIds() {
        return true;
    }
}
