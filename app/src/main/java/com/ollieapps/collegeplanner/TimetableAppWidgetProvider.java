package com.ollieapps.collegeplanner;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
import com.ollieapps.collegeplanner.Activities.LessonAddActivity;
import com.ollieapps.collegeplanner.Activities.MainActivity;
import com.ollieapps.collegeplanner.Activities.Widgets.TimetableWidgetService;
import com.ollieapps.collegeplanner.Backend.Date;

public class TimetableAppWidgetProvider extends AppWidgetProvider {

    // RemoteViews.setRemoteAdapter(int, Intent) and notifyAppWidgetViewDataChanged remain required for minSdk 24 compatibility.
    @SuppressWarnings("deprecation")
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        ComponentName thisWidget = new ComponentName(context, TimetableAppWidgetProvider.class);
        int[] allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget);

        for (int widgetId : allWidgetIds) {
            Intent svcIntent = new Intent(context, TimetableWidgetService.class);
            svcIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
            svcIntent.setData(Uri.parse(svcIntent.toUri(Intent.URI_INTENT_SCHEME)));

            RemoteViews widget = new RemoteViews(context.getPackageName(), R.layout.widget_timetable);
            Date date = new Date();
            widget.setTextViewText(R.id.timetable_title_widget, date.getDayLong(context));
            widget.setRemoteAdapter(R.id.listview_timetable_widget, svcIntent);

            // Explicit broadcast intent with FLAG_IMMUTABLE for Android 12+ / 16 compliance
            Intent updateIntent = new Intent(context, TimetableAppWidgetProvider.class);
            updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, allWidgetIds);
            PendingIntent pendingUpdateIntent = PendingIntent.getBroadcast(
                    context,
                    widgetId,
                    updateIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            widget.setOnClickPendingIntent(R.id.timetable_widget_refresh, pendingUpdateIntent);

            // Launch MainActivity when tapping the widget header
            Intent launchIntent = new Intent(context, MainActivity.class);
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pendingLaunchIntent = PendingIntent.getActivity(
                    context,
                    widgetId,
                    launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            widget.setOnClickPendingIntent(R.id.timetable_title_widget, pendingLaunchIntent);

            // Template PendingIntent for tapping individual lesson rows in the widget list
            Intent itemClickIntent = new Intent(context, LessonAddActivity.class);
            PendingIntent itemClickPendingIntent = PendingIntent.getActivity(
                    context,
                    widgetId,
                    itemClickIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
            widget.setPendingIntentTemplate(R.id.listview_timetable_widget, itemClickPendingIntent);

            appWidgetManager.updateAppWidget(widgetId, widget);
            appWidgetManager.notifyAppWidgetViewDataChanged(widgetId, R.id.listview_timetable_widget);
        }
        super.onUpdate(context, appWidgetManager, appWidgetIds);
    }

    public static void requestWidgetUpdate(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName componentName = new ComponentName(context, TimetableAppWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(componentName);
        if (ids != null && ids.length > 0) {
            Intent intent = new Intent(context, TimetableAppWidgetProvider.class);
            intent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            context.sendBroadcast(intent);
        }
    }
}
