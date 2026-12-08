package com.amjad.dailytrack.ui.homeFragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextSwitcher;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.model.Task;
import com.amjad.dailytrack.utils.TaskStorage;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private static final String USER_NAME = "Amjad";

    private TextView tvHello, tvGreeting, tvBadge;
    private TextView tvTasksDone, tvTasksTotal, tvFocus, tvMeetings, tvProgress;
    private TextSwitcher textSwitcher1;
    private ImageView ivRobot;
    private FrameLayout buttonNotification;
    private LinearLayout cardAskAi, llSchedule;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<String> tips = new ArrayList<>();
    private int tipsIndex = 0;
    private int highPending = 0;

    private final Runnable tipRunnable = new Runnable() {
        @Override
        public void run() {
            if (tips.isEmpty()) return;
            tipsIndex = (tipsIndex + 1) % tips.size();
            textSwitcher1.setText(tips.get(tipsIndex));
            handler.postDelayed(this, 4000);
        }
    };
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupTextSwitcher();
        setupClickListeners();
        setupRobot();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && isResumed()) loadDashboardData();
    }
    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacksAndMessages(null);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
    private void bindViews(View v) {
        tvHello = v.findViewById(R.id.tv_hello);
        tvGreeting = v.findViewById(R.id.tv_greeting);
        tvBadge = v.findViewById(R.id.tv_badge);
        tvTasksDone = v.findViewById(R.id.tv_tasks_done);
        tvTasksTotal = v.findViewById(R.id.tv_tasks_total);
        tvFocus = v.findViewById(R.id.tv_focus);
        tvMeetings = v.findViewById(R.id.tv_meetings);
        tvProgress = v.findViewById(R.id.tv_progress);
        textSwitcher1 = v.findViewById(R.id.textSwitcher1);
        ivRobot = v.findViewById(R.id.iv_robot);
        buttonNotification = v.findViewById(R.id.button_notification);
        cardAskAi = v.findViewById(R.id.card_ask_ai);
        llSchedule = v.findViewById(R.id.ll_schedule);
    }
    private void setupTextSwitcher() {
        int muted = ContextCompat.getColor(requireContext(), R.color.muted);
        for (int i = 0; i < 2; i++) {
            TextView tv = new TextView(requireContext());
            tv.setTextColor(muted);
            tv.setTextSize(13f);
            textSwitcher1.addView(tv);
        }
    }
    private void setupClickListeners() {
        buttonNotification.setOnClickListener(v -> {
            String msg = highPending == 0
                    ? "No high priority tasks pending"
                    : highPending + " high priority task" + (highPending == 1 ? "" : "s") + " pending";
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
        });

        View.OnClickListener ai = v -> Toast.makeText(requireContext(),
                "AI Assistant coming soon", Toast.LENGTH_SHORT).show();
        cardAskAi.setOnClickListener(ai);
        ivRobot.setOnClickListener(ai);
    }
    private void setupRobot() {
        android.animation.ObjectAnimator a =
                android.animation.ObjectAnimator.ofFloat(ivRobot, "translationY", 0f, -12f, 0f);
        a.setDuration(2400);
        a.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        a.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        a.start();
    }

    private void loadDashboardData() {
        ArrayList<Task> tasks = TaskStorage.load(requireContext());
        int today = TaskStorage.today();

        int total = tasks.size();
        int done = 0, meetings = 0, progressSum = 0;
        highPending = 0;
        float focus = 0f;

        for (Task t : tasks) {
            progressSum += t.progress;
            boolean isMeeting = t.categoryIndex() == 1;

            if (t.status == Task.DONE) {
                done++;
            } else {
                if (t.highPriority) highPending++;
                if (isMeeting) meetings++;
            }

            if (!isMeeting) {
                if (t.status == Task.DONE && t.doneDay == today) focus += t.hours;
                else if (t.status == Task.IN_PROGRESS) focus += t.hours * t.progress / 100f;
            }
        }

        int percent = total == 0 ? 0 : Math.round(progressSum / (float) total);
        int pending = total - done;

        tvHello.setText("Hello, " + USER_NAME + " 👋");
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        tvGreeting.setText(hour < 12 ? "Good Morning!" : hour < 17 ? "Good Afternoon!" : "Good Evening!");

        tvTasksDone.setText(String.valueOf(done));
        tvTasksTotal.setText("/" + total);
        tvFocus.setText(String.format(Locale.US, "%.1f", focus));
        tvMeetings.setText(String.valueOf(meetings));
        tvProgress.setText(percent + "%");

        tvBadge.setText(String.valueOf(highPending));
        tvBadge.setVisibility(highPending == 0 ? View.GONE : View.VISIBLE);

        buildTips(total, pending, highPending, focus, percent);
        buildSchedule(tasks);
    }
    private void buildTips(int total, int pending, int high, float focus, int percent) {
        tips.clear();
        if (total == 0) {
            tips.add("Add your first task from the Tasks tab");
        } else {
            if (pending == 0) tips.add("All tasks done. Great work!");
            else tips.add("You have " + pending + " task" + (pending == 1 ? "" : "s") + " pending");
            if (high > 0) tips.add(high + " high priority task" + (high == 1 ? "" : "s") + " need attention");
            tips.add(String.format(Locale.US, "Focus time: %.1f hrs today", focus));
            tips.add("You're " + percent + "% through your tasks");
        }
        handler.removeCallbacks(tipRunnable);
        tipsIndex = 0;
        textSwitcher1.setCurrentText(tips.get(0));
        if (tips.size() > 1) handler.postDelayed(tipRunnable, 4000);
    }
    private void buildSchedule(List<Task> tasks) {
        llSchedule.removeAllViews();

        Calendar c = Calendar.getInstance();
        int now = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);

        List<Task> timed = new ArrayList<>(), untimed = new ArrayList<>();
        for (Task t : tasks) {
            if (t.status == Task.DONE) continue;
            if (t.startMin >= 0) timed.add(t); else untimed.add(t);
        }
        Collections.sort(timed, (a, b) -> a.startMin - b.startMin);
        Collections.sort(untimed, (a, b) -> urgency(b) - urgency(a));

        List<Task> ordered = new ArrayList<>();
        for (Task t : timed) if (t.endMin() > now) ordered.add(t);
        for (Task t : timed) if (t.endMin() <= now) ordered.add(t);
        ordered.addAll(untimed);

        if (ordered.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("All caught up 🎉\nAdd a new task from the Tasks tab.");
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.muted));
            empty.setTextSize(13f);
            empty.setPadding(0, 28, 0, 28);
            empty.setGravity(Gravity.CENTER);
            llSchedule.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }

        int[] icons = {R.drawable.ic_people, R.drawable.ic_palette, R.drawable.ic_work};
        int[] bgs = {R.drawable.bg_sched_purple, R.drawable.bg_sched_orange, R.drawable.bg_sched_blue};

        LayoutInflater inf = LayoutInflater.from(requireContext());
        int count = Math.min(3, ordered.size());

        for (int i = 0; i < count; i++) {
            Task t = ordered.get(i);
            View row = inf.inflate(R.layout.item_schedule, llSchedule, false);

            ImageView icon = row.findViewById(R.id.iv_icon);
            icon.setImageResource(icons[i]);
            icon.setBackgroundResource(bgs[i]);

            ((TextView) row.findViewById(R.id.tv_title)).setText(t.title);
            ((TextView) row.findViewById(R.id.tv_sub)).setText(t.timeRange());

            TextView tag = row.findViewById(R.id.tv_tag);
            if (i == 0 && t.startMin >= 0 && t.endMin() > now) {
                tag.setText(t.startMin <= now ? "Now" : inText(t.startMin - now));
                tag.setVisibility(View.VISIBLE);
            } else {
                tag.setVisibility(View.GONE);
            }

            if (i == count - 1) row.findViewById(R.id.v_divider).setVisibility(View.GONE);
            llSchedule.addView(row);
        }
    }
    private String inText(int minutes) {
        if (minutes < 60) return "In " + minutes + " min";
        int h = minutes / 60, m = minutes % 60;
        return m == 0 ? "In " + h + " hr" : "In " + h + " hr " + m + " min";
    }

    private int urgency(Task t) {
        return (t.highPriority ? 2 : 0) + (t.status == Task.IN_PROGRESS ? 1 : 0);
    }
}