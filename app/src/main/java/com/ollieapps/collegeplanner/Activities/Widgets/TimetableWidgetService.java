package com.ollieapps.collegeplanner.Activities.Widgets;

import android.content.Intent;
import android.widget.RemoteViewsService;

public class TimetableWidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new TimetableViewsFactory(getApplicationContext(), intent);
    }
}
