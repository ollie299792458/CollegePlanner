package com.ollieapps.collegeplanner.Adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import com.ollieapps.collegeplanner.Backend.Date;
import com.ollieapps.collegeplanner.Backend.HomeworkDataSource;
import com.ollieapps.collegeplanner.Backend.HomeworkItem;
import com.ollieapps.collegeplanner.R;
import java.util.ArrayList;

public class HomeworkListAdapterExpandable extends ArrayAdapter<HomeworkItem> {
    private final Activity context;
    private final ArrayList<HomeworkItem> values;

    static class ViewHolder {
        TextView date;
        ImageView image;
        TextView subject;
        TextView teacher;
        TextView text;
    }

    public HomeworkListAdapterExpandable(Activity context, ArrayList<HomeworkItem> values) {
        super(context, R.layout.listitem_homework_longer, values);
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
            rowView = inflater.inflate(R.layout.listitem_homework_longer, parent, false);
            holder = new ViewHolder();
            holder.text = rowView.findViewById(R.id.listitem_homework_list_longer_text);
            holder.image = rowView.findViewById(R.id.listitem_homework_list_longer_delete);
            holder.date = rowView.findViewById(R.id.listitem_homework_list_longer_duedate);
            holder.subject = rowView.findViewById(R.id.listitem_homework_list_longer_subject);
            holder.teacher = rowView.findViewById(R.id.listitem_homework_list_longer_teacher);
            rowView.setTag(holder);
        } else {
            holder = (ViewHolder) rowView.getTag();
        }

        HomeworkItem item = this.values.get(position);
        holder.text.setText(item.getData());
        holder.date.setText(Date.formatDueDateForDisplay(item.getDueDate()));
        holder.teacher.setText(item.getTeacher());
        holder.subject.setText(item.getSubject());
        holder.image.setOnClickListener(v -> new AlertDialog.Builder(this.context)
                .setTitle(R.string.delete_item)
                .setMessage(R.string.homework_delete_detail)
                .setPositiveButton(R.string.ok, (dialog, whichButton) -> {
                    HomeworkDataSource hds = new HomeworkDataSource(this.context);
                    hds.open();
                    hds.deleteHomeworkItem(item);
                    hds.close();
                    this.values.remove(item);
                    notifyDataSetChanged();
                })
                .setNegativeButton(R.string.cancel, null)
                .show());
        return rowView;
    }
}
