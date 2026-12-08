package com.amjad.dailytrack.utils;

import android.content.Context;

import com.amjad.dailytrack.model.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class Assistant {

    public static String help() {
        return "Try asking:\n• what is pending\n• high priority\n• what should I do next\n"
                + "• focus time\n• my progress\n• add Buy groceries";
    }

    public static String reply(Context c, String raw) {
        String q = raw.trim();
        String l = q.toLowerCase(Locale.US);
        ArrayList<Task> tasks = TaskStorage.load(c);

        if (l.isEmpty()) return help();

        if (l.startsWith("add ")) {
            String title = q.substring(4).trim();
            if (title.isEmpty()) return "Tell me the task name, for example: add Buy groceries";
            title = Character.toUpperCase(title.charAt(0)) + title.substring(1);
            String cat = l.contains("meeting") ? "Meetings"
                    : (l.contains("learn") || l.contains("study") || l.contains("course")) ? "Learning"
                    : "Other";
            boolean high = l.contains("urgent") || l.contains("important");
            tasks.add(0, new Task(title, high, Task.TODO, 0, cat, 1f, -1, -1));
            TaskStorage.save(c, tasks);
            return "Added \"" + title + "\" to your tasks" + (high ? " as high priority." : ".");
        }

        List<Task> pending = new ArrayList<>(), high = new ArrayList<>();
        int done = 0, progressSum = 0, meetings = 0;
        float focus = 0f;
        for (Task t : tasks) {
            progressSum += t.progress;
            boolean isMeeting = t.categoryIndex() == 1;
            if (t.status == Task.DONE) done++;
            else {
                pending.add(t);
                if (t.highPriority) high.add(t);
                if (isMeeting) meetings++;
            }
            if (!isMeeting) {
                if (t.status == Task.DONE && TaskStorage.isToday(t.doneAt)) focus += t.hours;
                else if (t.status == Task.IN_PROGRESS) focus += t.hours * t.progress / 100f;
            }
        }
        int percent = tasks.isEmpty() ? 0 : Math.round(progressSum / (float) tasks.size());

        if (has(l, "high", "priority", "urgent", "important")) {
            return high.isEmpty() ? "No high priority tasks pending. Nice!"
                    : high.size() + " high priority:\n" + list(high);
        }
        if (has(l, "meeting")) {
            return meetings == 0 ? "No meetings pending." : meetings + " meeting task(s) pending.";
        }
        if (has(l, "focus", "hours", "hrs")) {
            return String.format(Locale.US, "Your focus time today is %.1f hrs.", focus);
        }
        if (has(l, "progress", "score", "percent")) {
            return "You're " + percent + "% through your tasks. " + done + " of "
                    + tasks.size() + " are done.";
        }
        if (has(l, "done", "complete", "finished")) {
            return done + " of " + tasks.size() + " tasks are done.";
        }
        if (has(l, "next", "should", "start", "now")) {
            if (pending.isEmpty()) return "Everything is done. Enjoy your day!";
            Collections.sort(pending, (a, b) -> score(b) - score(a));
            Task t = pending.get(0);
            return "Start with \"" + t.title + "\"" + (t.highPriority ? " (high priority)" : "")
                    + ". " + t.timeRange() + ".";
        }
        if (has(l, "pending", "left", "todo", "to do", "task", "remaining")) {
            return pending.isEmpty() ? "No pending tasks. Great work!"
                    : pending.size() + " pending:\n" + list(pending);
        }
        return "I did not understand that.\n\n" + help();
    }
    private static boolean has(String text, String... words) {
        for (String w : words) if (text.contains(w)) return true;
        return false;
    }
    private static int score(Task t) {
        return (t.highPriority ? 2 : 0) + (t.status == Task.IN_PROGRESS ? 1 : 0);
    }
    private static String list(List<Task> l) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(5, l.size()); i++) {
            sb.append("• ").append(l.get(i).title).append("\n");
        }
        if (l.size() > 5) sb.append("+ ").append(l.size() - 5).append(" more");
        return sb.toString().trim();
    }
}