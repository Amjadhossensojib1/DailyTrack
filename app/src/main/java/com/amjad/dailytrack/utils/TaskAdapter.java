package com.amjad.dailytrack.utils;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.model.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Listener {
        void onToggle(Task task);

        void onAdvance(Task task);

        void onDelete(Task task);
    }

    private static class Section {
        final String title;
        final int count;
        final boolean dot;

        Section(String t, int c, boolean d) {
            title = t;
            count = c;
            dot = d;
        }
    }

    private static final int TYPE_SECTION = 0, TYPE_TASK = 1;
    public static final int FILTER_ALL = -1;

    private final List<Object> rows = new ArrayList<>();
    private final Listener listener;

    public TaskAdapter(Listener listener) {
        this.listener = listener;
    }
    public void submit(List<Task> all, int filter) {
        List<Task> high = new ArrayList<>(), other = new ArrayList<>();
        for (Task t : all) {
            if (filter != FILTER_ALL && t.status != filter) continue;
            if (t.highPriority && t.status != Task.DONE) high.add(t);
            else other.add(t);
        }
        rows.clear();
        if (!high.isEmpty()) {
            rows.add(new Section("High Priority", high.size(), true));
            rows.addAll(high);
        }
        if (!other.isEmpty()) {
            rows.add(new Section("Other Tasks", other.size(), false));
            rows.addAll(other);
        }
        notifyDataSetChanged();
    }
    public boolean isEmpty() {
        return rows.isEmpty();
    }
    @Override
    public int getItemViewType(int p) {
        return rows.get(p) instanceof Section ? TYPE_SECTION : TYPE_TASK;
    }
    @Override
    public int getItemCount() {
        return rows.size();
    }
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (type == TYPE_SECTION)
            return new SectionHolder(inf.inflate(R.layout.item_section, parent, false));
        return new TaskHolder(inf.inflate(R.layout.item_task, parent, false));
    }
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int position) {
        Object row = rows.get(position);
        if (h instanceof SectionHolder) {
            Section s = (Section) row;
            SectionHolder sh = (SectionHolder) h;
            sh.title.setText(s.title);
            sh.dot.setVisibility(s.dot ? View.VISIBLE : View.GONE);
            sh.count.setText(s.count + (s.count == 1 ? " Task" : " Tasks"));
        } else {
            bindTask((TaskHolder) h, (Task) row);
        }
    }
    private void bindTask(TaskHolder h, Task t) {
        h.icon.setText(t.icon());
        h.icon.getBackground().mutate().setTint(t.iconBg());
        h.title.setText(t.title);

        int bg, fg;
        String label;
        if (t.highPriority && t.status != Task.DONE) {
            label = "High priority";
            bg = R.color.tag_high_bg;
            fg = R.color.tag_high_text;
        } else if (t.status == Task.DONE) {
            label = "Done";
            bg = R.color.tag_blue_bg;
            fg = R.color.tag_blue_text;
        } else if (t.status == Task.IN_PROGRESS) {
            label = "In Progress";
            bg = R.color.tag_blue_bg;
            fg = R.color.tag_blue_text;
        } else {
            label = "To Do";
            bg = R.color.tag_green_bg;
            fg = R.color.tag_green_text;
        }
        h.tag.setText(label);
        h.tag.setTextColor(ContextCompat.getColor(h.itemView.getContext(), fg));
        h.tag.getBackground().mutate().setTint(ContextCompat.getColor(h.itemView.getContext(), bg));

        if (t.status == Task.TODO) {
            h.progressRow.setVisibility(View.GONE);
        } else {
            h.progressRow.setVisibility(View.VISIBLE);
            h.progress.setProgress(t.progress);
            h.percent.setText(t.progress + "%");
        }

        boolean done = t.status == Task.DONE;
        h.check.setBackgroundResource(done ? R.drawable.bg_check_on : R.drawable.bg_check_off);
        h.check.setText(done ? "✓" : "");
        h.check.setOnClickListener(v -> listener.onToggle(t));

        h.itemView.setOnClickListener(v -> listener.onAdvance(t));
        h.itemView.setOnLongClickListener(v -> {
            listener.onDelete(t);
            return true;
        });
    }
    static class SectionHolder extends RecyclerView.ViewHolder {
        final TextView title, dot, count;

        SectionHolder(View v) {
            super(v);
            title = v.findViewById(R.id.tv_section_title);
            dot = v.findViewById(R.id.tv_section_dot);
            count = v.findViewById(R.id.tv_section_count);
        }
    }
    static class TaskHolder extends RecyclerView.ViewHolder {
        final TextView icon, title, tag, percent, check;
        final ProgressBar progress;
        final LinearLayout progressRow;
        TaskHolder(View v) {
            super(v);
            icon = v.findViewById(R.id.tv_icon);
            title = v.findViewById(R.id.tv_title);
            tag = v.findViewById(R.id.tv_tag);
            percent = v.findViewById(R.id.tv_percent);
            check = v.findViewById(R.id.tv_check);
            progress = v.findViewById(R.id.pb_progress);
            progressRow = v.findViewById(R.id.ll_progress);
        }
    }
}