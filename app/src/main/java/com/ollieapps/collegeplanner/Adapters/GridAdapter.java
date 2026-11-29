package com.ollieapps.collegeplanner.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.ollieapps.collegeplanner.Backend.TimetableDataSource;
import com.ollieapps.collegeplanner.Backend.TimetableItem;
import com.ollieapps.collegeplanner.R;
import java.util.ArrayList;

public class GridAdapter extends BaseAdapter {
    private static final int GRID_CELL_COUNT = 25;
    private final Context context;
    private final ArrayList<TimetableItem> timetableItems = new ArrayList<>(GRID_CELL_COUNT);

    static class ViewHolder {
        LinearLayout layout;
        TextView subject;
        TextView teacher;
        TextView room;
    }

    public GridAdapter(Context context) {
        this.context = context;
        reload();
    }

    public void reload() {
        this.timetableItems.clear();
        this.timetableItems.addAll(getTimetableGrid(this.context));
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View gridView = convertView;
        ViewHolder holder;
        if (gridView == null) {
            LayoutInflater inflater = LayoutInflater.from(this.context);
            gridView = inflater.inflate(R.layout.listitem_timetable_grid, parent, false);
            holder = new ViewHolder();
            holder.layout = gridView.findViewById(R.id.griditem_timetable_layout);
            holder.subject = gridView.findViewById(R.id.griditem_timetable_subject);
            holder.teacher = gridView.findViewById(R.id.griditem_timetable_teacher);
            holder.room = gridView.findViewById(R.id.griditem_timetable_room);
            gridView.setTag(holder);
        } else {
            holder = (ViewHolder) gridView.getTag();
        }

        TimetableItem item = this.timetableItems.get(position);
        holder.layout.setBackgroundResource(R.drawable.rect);
        holder.subject.setText(item.getSubject());
        holder.teacher.setText(item.getTeacher());
        holder.room.setText(item.getRoom());
        holder.teacher.setEnabled(true);
        holder.teacher.setVisibility(View.VISIBLE);

        final TextView subjectView = holder.subject;
        final TextView teacherView = holder.teacher;
        subjectView.post(() -> {
            if (subjectView.getLineCount() > 1) {
                teacherView.setEnabled(false);
                teacherView.setVisibility(View.INVISIBLE);
            } else {
                teacherView.setEnabled(true);
                teacherView.setVisibility(View.VISIBLE);
            }
        });
        return gridView;
    }

    @Override
    public int getCount() {
        return this.timetableItems.size();
    }

    @Override
    public TimetableItem getItem(int position) {
        return this.timetableItems.get(position);
    }

    @Override
    public long getItemId(int position) {
        return this.timetableItems.get(position).getId();
    }

    public ArrayList<TimetableItem> getTimetableGrid(Context c) {
        TimetableDataSource tds = new TimetableDataSource(c);
        tds.open();
        tds.ensureInitialized();
        ArrayList<TimetableItem> timetableList = tds.getAllTimetableItems();
        tds.close();

        ArrayList<TimetableItem> timetableGrid = new ArrayList<>(GRID_CELL_COUNT);
        for (int i = 0; i < GRID_CELL_COUNT; i++) {
            if (i < timetableList.size()) {
                timetableGrid.add(timetableList.get(i));
            } else {
                timetableGrid.add(new TimetableItem());
            }
        }
        return timetableGrid;
    }
}
