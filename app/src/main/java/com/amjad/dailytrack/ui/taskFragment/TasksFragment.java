package com.amjad.dailytrack.ui.taskFragment;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.model.Task;
import com.amjad.dailytrack.ui.analytics.AnalyticsActivity;
import com.amjad.dailytrack.utils.TaskAdapter;
import com.amjad.dailytrack.utils.TaskStorage;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class TasksFragment extends Fragment implements TaskAdapter.Listener {

    private ArrayList<Task> tasks = new ArrayList<>();
    private TaskAdapter adapter;
    private int filter = TaskAdapter.FILTER_ALL;
    private TextView chipAll, chipTodo, chipProgress, chipDone, tvEmpty;

    public TasksFragment() { }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tasks, container, false);

        tasks = TaskStorage.load(requireContext());

        RecyclerView rv = view.findViewById(R.id.rv_tasks);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TaskAdapter(this);
        rv.setAdapter(adapter);

        tvEmpty = view.findViewById(R.id.tv_empty);
        chipAll = view.findViewById(R.id.chip_all);
        chipTodo = view.findViewById(R.id.chip_todo);
        chipProgress = view.findViewById(R.id.chip_progress);
        chipDone = view.findViewById(R.id.chip_done);

        chipAll.setOnClickListener(v -> setFilter(TaskAdapter.FILTER_ALL));
        chipTodo.setOnClickListener(v -> setFilter(Task.TODO));
        chipProgress.setOnClickListener(v -> setFilter(Task.IN_PROGRESS));
        chipDone.setOnClickListener(v -> setFilter(Task.DONE));

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        view.findViewById(R.id.btn_analytics).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AnalyticsActivity.class)));

        FloatingActionButton fab = view.findViewById(R.id.fab_add_task);
        fab.setOnClickListener(v -> showAddDialog());

        refresh();
        return view;
    }

    @Override
    public void onToggle(Task t) {
        if (t.status != Task.DONE) {
            t.prevStatus = t.status;
            t.prevProgress = t.progress;
            complete(t);
        } else {
            t.status = t.prevStatus == Task.DONE ? Task.IN_PROGRESS : t.prevStatus;
            t.progress = t.prevProgress;
            t.doneDay = -1;
        }
        saveAndRefresh();
    }

    @Override
    public void onAdvance(Task t) {
        if (t.status == Task.DONE) {
            Toast.makeText(requireContext(), "Already done", Toast.LENGTH_SHORT).show();
            return;
        }
        if (t.status == Task.TODO) {
            t.status = Task.IN_PROGRESS;
            t.progress = 10;
        } else {
            t.progress = Math.min(100, t.progress + 10);
            if (t.progress >= 100) complete(t);
        }
        saveAndRefresh();
    }
    @Override
    public void onDelete(Task t) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete task?")
                .setMessage(t.title)
                .setPositiveButton("Delete", (d, w) -> {
                    tasks.remove(t);
                    saveAndRefresh();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void complete(Task t) {
        t.status = Task.DONE;
        t.progress = 100;
        t.doneDay = TaskStorage.today();
    }

    private void showAddDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        EditText etTitle = form.findViewById(R.id.et_title);
        EditText etHours = form.findViewById(R.id.et_hours);
        Spinner spCategory = form.findViewById(R.id.sp_category);
        CheckBox cbHigh = form.findViewById(R.id.cb_high);
        TextView tvTime = form.findViewById(R.id.tv_time);

        spCategory.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, Task.CATEGORIES));

        final int[] startMin = {-1};
        tvTime.setOnClickListener(v -> {
            int h = startMin[0] >= 0 ? startMin[0] / 60 : 9;
            int m = startMin[0] >= 0 ? startMin[0] % 60 : 0;
            new TimePickerDialog(requireContext(), (picker, hour, minute) -> {
                startMin[0] = hour * 60 + minute;
                tvTime.setText("🕒  " + Task.fmt(startMin[0]));
            }, h, m, false).show();
        });

        new AlertDialog.Builder(requireContext())
                .setTitle("New task")
                .setView(form)
                .setPositiveButton("Add", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(requireContext(), "Enter a title", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    float hours = 1f;
                    try { hours = Float.parseFloat(etHours.getText().toString().trim()); }
                    catch (Exception ignored) { }

                    Task t = new Task(title, cbHigh.isChecked(), Task.TODO, 0,
                            (String) spCategory.getSelectedItem(), hours, -1, startMin[0]);
                    tasks.add(0, t);
                    saveAndRefresh();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setFilter(int f) {
        filter = f;
        refresh();
    }

    private void saveAndRefresh() {
        TaskStorage.save(requireContext(), tasks);
        refresh();
    }
    private void refresh() {
        adapter.submit(tasks, filter);
        tvEmpty.setVisibility(adapter.isEmpty() ? View.VISIBLE : View.GONE);
        styleChip(chipAll, filter == TaskAdapter.FILTER_ALL);
        styleChip(chipTodo, filter == Task.TODO);
        styleChip(chipProgress, filter == Task.IN_PROGRESS);
        styleChip(chipDone, filter == Task.DONE);
    }
    private void styleChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_on : R.drawable.bg_chip_off);
        chip.setTextColor(ContextCompat.getColor(requireContext(),
                selected ? android.R.color.white : R.color.ink));
    }
}