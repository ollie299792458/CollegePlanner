package com.ollieapps.collegeplanner.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.ollieapps.collegeplanner.Backend.TimetableItem;
import com.ollieapps.collegeplanner.R;
import java.util.ArrayList;

public class TimetableListAdapter extends ArrayAdapter<TimetableItem> {
    private final Activity context;
    private final ArrayList<TimetableItem> values;

    static class ViewHolder {
        TextView room;
        TextView subject;
        TextView teacher;
    }

    public TimetableListAdapter(Activity context, ArrayList<TimetableItem> values) {
        super(context, R.layout.listitem_timetable, values);
        this.context = context;
        this.values = values;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View rowView = convertView;
        ViewHolder holder;
        if (rowView == null) {
            LayoutInflater inflater = this.context.getLayoutInflater();
            rowView = inflater.inflate(R.layout.listitem_timetable, parent, false);
            holder = new ViewHolder();
            holder.subject = rowView.findViewById(R.id.homework_duedate);
            holder.teacher = rowView.findViewById(R.id.timetable_list_teacher);
            holder.room = rowView.findViewById(R.id.timetable_list_room);
            rowView.setTag(holder);
        } else {
            holder = (ViewHolder) rowView.getTag();
        }

        TimetableItem item = this.values.get(position);
        holder.subject.setText(item.getSubject());
        holder.room.setText(item.getRoom());
        holder.teacher.setText(item.getTeacher());
        return rowView;
    }
}
