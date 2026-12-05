package com.schedule.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import java.util.Calendar;

public class ScheduleWidget extends AppWidgetProvider {

    static String[][] SCHEDULE_MON = {
        {"Разговоры о важном","8:00","8:40"},
        {"Осн. геом.граф.к.","8:50","9:30"},
        {"Физкультура","9:50","10:30"},
        {"Проект","10:50","11:30"},
        {"Информатика","11:50","12:30"},
        {"Алг. и нач. мат.ан.","12:50","13:30"},
        {"Вероят. и стат.","13:40","14:20"}
    };
    static String[][] SCHEDULE_TUE = {
        {"Иностранный язык","8:00","8:40"},
        {"Химия","8:50","9:30"},
        {"Геометрия","9:50","10:30"},
        {"Обществознание","10:50","11:30"},
        {"География","11:50","12:30"},
        {"Избр. вопросы матем.","12:50","13:30"},
        {"Физика","13:40","14:20"}
    };
    static String[][] SCHEDULE_WED = {
        {"Физика","8:00","8:40"},
        {"История","8:50","9:30"},
        {"Обществознание","9:50","10:30"},
        {"Литература","10:50","11:30"},
        {"Физика","11:50","12:30"},
        {"Информатика","12:50","13:30"},
        {"Информатика","13:40","14:20"}
    };
    static String[][] SCHEDULE_THU = {
        {"Россия-мои горизонты","8:00","8:40"},
        {"Рус. язык","8:50","9:30"},
        {"Алг. и нач. мат.ан.","9:50","10:30"},
        {"Информатика","10:50","11:30"},
        {"Рус. яз: т. и п.","11:50","12:30"},
        {"Геометрия","12:50","13:30"},
        {"ОБЗР","13:40","14:20"}
    };
    static String[][] SCHEDULE_FRI = {
        {"Рус. язык","8:00","8:40"},
        {"Иностранный язык","8:50","9:30"},
        {"Биология","9:50","10:30"},
        {"Литература","10:50","11:30"},
        {"Физкультура","11:50","12:30"},
        {"Физика","12:50","13:30"}
    };
    static String[][] SCHEDULE_SAT = {
        {"Иностранный язык","8:00","8:40"},
        {"Физика","8:45","9:25"},
        {"Литература","9:30","10:10"},
        {"История","10:15","10:55"}
    };

    static int toMin(String t) {
        String[] p = t.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    static String[][] getSchedule(int dow) {
        switch(dow) {
            case Calendar.MONDAY: return SCHEDULE_MON;
            case Calendar.TUESDAY: return SCHEDULE_TUE;
            case Calendar.WEDNESDAY: return SCHEDULE_WED;
            case Calendar.THURSDAY: return SCHEDULE_THU;
            case Calendar.FRIDAY: return SCHEDULE_FRI;
            case Calendar.SATURDAY: return SCHEDULE_SAT;
            default: return null;
        }
    }

    static String[] getDayName(int dow) {
        switch(dow) {
            case Calendar.MONDAY: return new String[]{"ПОНЕДЕЛЬНИК"};
            case Calendar.TUESDAY: return new String[]{"ВТОРНИК"};
            case Calendar.WEDNESDAY: return new String[]{"СРЕДА"};
            case Calendar.THURSDAY: return new String[]{"ЧЕТВЕРГ"};
            case Calendar.FRIDAY: return new String[]{"ПЯТНИЦА"};
            case Calendar.SATURDAY: return new String[]{"СУББОТА"};
            default: return new String[]{"ВОСКРЕСЕНЬЕ"};
        }
    }

    static void updateWidget(Context context, AppWidgetManager mgr, int id) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);

        Calendar cal = Calendar.getInstance();
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);

        views.setTextViewText(R.id.widget_day, getDayName(dow)[0]);

        String[][] schedule = getSchedule(dow);

        if (schedule == null) {
            views.setTextViewText(R.id.widget_lesson, "Выходной 🎉");
            views.setTextViewText(R.id.widget_status, "");
            views.setTextViewText(R.id.widget_time, "");
        } else {
            String lessonName = null;
            String status = null;
            String timeStr = null;

            for (int i = 0; i < schedule.length; i++) {
                int start = toMin(schedule[i][1]);
                int end = toMin(schedule[i][2]);
                if (nowMin >= start && nowMin < end) {
                    lessonName = schedule[i][0];
                    int remaining = end - nowMin;
                    status = "Урок " + (i+1) + " • осталось " + remaining + " мин";
                    timeStr = schedule[i][1] + " — " + schedule[i][2];
                    break;
                }
                if (nowMin < start) {
                    lessonName = schedule[i][0];
                    int before = start - nowMin;
                    status = "До урока " + (i+1) + " • " + before + " мин";
                    timeStr = schedule[i][1] + " — " + schedule[i][2];
                    break;
                }
            }

            if (lessonName == null) {
                views.setTextViewText(R.id.widget_lesson, "Уроки закончились");
                views.setTextViewText(R.id.widget_status, "");
                views.setTextViewText(R.id.widget_time, "");
            } else {
                views.setTextViewText(R.id.widget_lesson, lessonName);
                views.setTextViewText(R.id.widget_status, status);
                views.setTextViewText(R.id.widget_time, timeStr);
            }
        }

        mgr.updateAppWidget(id, views);
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) updateWidget(ctx, mgr, id);
    }
}
