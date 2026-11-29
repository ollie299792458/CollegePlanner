# Keep AppWidgetProvider and RemoteViewsService classes referenced in AndroidManifest.xml
-keep class com.ollieapps.collegeplanner.TimetableAppWidgetProvider { *; }
-keep class com.ollieapps.collegeplanner.Activities.Widgets.TimetableWidgetService { *; }

# Keep Fragments referenced in XML layouts
-keep class com.ollieapps.collegeplanner.Activities.Fragments.** { *; }
