package com.amjad.dailytrack.ui.analytics;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.model.Task;
import com.amjad.dailytrack.utils.TaskStorage;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AnalyticsActivity extends AppCompatActivity {

    private static final int DAY = 0, WEEK = 1, MONTH = 2, YEAR = 3;

    private static final String[] PERIOD_NAME = {"Today", "This Week", "This Month", "This Year"};
    private static final String[] VS_TEXT = {"vs yesterday", "vs last week", "vs last month", "vs last year"};
    private static final String[][] LABELS = {
            {"12a", "4a", "8a", "12p", "4p", "8p"},
            {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"},
            {"W1", "W2", "W3", "W4", "W5"},
            {"J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D"}
    };

    private int period = WEEK;
    private TextView[] chips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        getWindow().setStatusBarColor(Color.parseColor("#F4EFFF"));
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        chips = new TextView[]{
                findViewById(R.id.chip_day), findViewById(R.id.chip_week),
                findViewById(R.id.chip_month), findViewById(R.id.chip_year)};
        for (int i = 0; i < chips.length; i++) {
            final int p = i;
            chips[i].setOnClickListener(v -> setPeriod(p));
        }
        setPeriod(WEEK);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (chips != null) render();
    }
    private void setPeriod(int p) {
        period = p;
        for (int i = 0; i < chips.length; i++) {
            boolean on = i == p;
            chips[i].setBackgroundResource(on ? R.drawable.bg_chip_on : R.drawable.bg_chip_off);
            chips[i].setTextColor(ContextCompat.getColor(this,
                    on ? android.R.color.white : R.color.ink));
        }
        render();
    }
    private long[] range(int offset) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        long start, end;
        switch (period) {
            case DAY:
                c.add(Calendar.DAY_OF_YEAR, offset);
                start = c.getTimeInMillis();
                c.add(Calendar.DAY_OF_YEAR, 1);
                end = c.getTimeInMillis();
                break;
            case WEEK:
                c.add(Calendar.DAY_OF_YEAR, -TaskStorage.today());
                c.add(Calendar.DAY_OF_YEAR, 7 * offset);
                start = c.getTimeInMillis();
                c.add(Calendar.DAY_OF_YEAR, 7);
                end = c.getTimeInMillis();
                break;
            case MONTH:
                c.set(Calendar.DAY_OF_MONTH, 1);
                c.add(Calendar.MONTH, offset);
                start = c.getTimeInMillis();
                c.add(Calendar.MONTH, 1);
                end = c.getTimeInMillis();
                break;
            default:
                c.set(Calendar.DAY_OF_YEAR, 1);
                c.add(Calendar.YEAR, offset);
                start = c.getTimeInMillis();
                c.add(Calendar.YEAR, 1);
                end = c.getTimeInMillis();
        }
        return new long[]{start, end};
    }
    private int bucket(long ms) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ms);
        switch (period) {
            case DAY:
                return c.get(Calendar.HOUR_OF_DAY) / 4;
            case WEEK:
                return (c.get(Calendar.DAY_OF_WEEK) + 5) % 7;
            case MONTH:
                return Math.min(4, (c.get(Calendar.DAY_OF_MONTH) - 1) / 7);
            default:
                return c.get(Calendar.MONTH);
        }
    }
    private void render() {
        ArrayList<Task> tasks = TaskStorage.load(this);
        long[] cur = range(0), prev = range(-1);

        float[] cat = new float[Task.CATEGORIES.length];
        float[] bars = new float[LABELS[period].length];
        float curHours = 0f, prevHours = 0f;
        int doneCount = 0, pending = 0;

        for (Task t : tasks) {
            if (t.status != Task.DONE) {
                pending++;
                continue;
            }
            if (t.doneAt >= cur[0] && t.doneAt < cur[1]) {
                doneCount++;
                cat[t.categoryIndex()] += t.hours;
                bars[bucket(t.doneAt)] += t.hours;
                curHours += t.hours;
            } else if (t.doneAt >= prev[0] && t.doneAt < prev[1]) {
                prevHours += t.hours;
            }
        }

        int denom = doneCount + pending;
        int score = denom == 0 ? 0 : Math.round(doneCount * 100f / denom);
        ((TextView) findViewById(R.id.tv_score)).setText(String.valueOf(score));
        ((TextView) findViewById(R.id.tv_score_text)).setText(
                score >= 80 ? "Excellent" : score >= 60 ? "Good"
                        : score >= 40 ? "Keep going" : "Just getting started");

        String delta;
        if (prevHours > 0f) {
            int pct = Math.round((curHours - prevHours) / prevHours * 100f);
            delta = (pct >= 0 ? "↗ " : "↘ ") + Math.abs(pct) + "%";
        } else {
            delta = curHours > 0f ? "↗ New" : "–";
        }
        ((TextView) findViewById(R.id.tv_delta)).setText(delta);
        ((TextView) findViewById(R.id.tv_vs)).setText(VS_TEXT[period]);

        ((TextView) findViewById(R.id.tv_dist_period)).setText(PERIOD_NAME[period] + " ⌄");
        ((TextView) findViewById(R.id.tv_focus_period)).setText(PERIOD_NAME[period] + " ⌄");

        int[] colors = {
                ContextCompat.getColor(this, R.color.cat_deep),
                ContextCompat.getColor(this, R.color.cat_meet),
                ContextCompat.getColor(this, R.color.cat_learn),
                ContextCompat.getColor(this, R.color.cat_other)
        };
        ((DonutChartView) findViewById(R.id.donut)).setData(cat, colors);
        ((TextView) findViewById(R.id.tv_total_hours))
                .setText(String.format(Locale.US, "%.1f", curHours));

        LinearLayout legend = findViewById(R.id.ll_legend);
        legend.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(this);
        for (int i = 0; i < Task.CATEGORIES.length; i++) {
            View row = inf.inflate(R.layout.item_legend, legend, false);
            row.findViewById(R.id.v_dot).setBackgroundTintList(ColorStateList.valueOf(colors[i]));
            ((TextView) row.findViewById(R.id.tv_name)).setText(Task.CATEGORIES[i]);
            int pct = curHours > 0 ? Math.round(cat[i] / curHours * 100f) : 0;
            ((TextView) row.findViewById(R.id.tv_value))
                    .setText(String.format(Locale.US, "%.1f hrs (%d%%)", cat[i], pct));
            legend.addView(row);
        }

        ((BarChartView) findViewById(R.id.bar_chart)).setData(bars, LABELS[period]);
    }
}