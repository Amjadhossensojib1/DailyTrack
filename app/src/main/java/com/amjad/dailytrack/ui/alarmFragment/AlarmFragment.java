package com.amjad.dailytrack.ui.alarmFragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.model.Alarmitem;
import com.amjad.dailytrack.utils.AlarmAdapter;
import com.amjad.dailytrack.utils.AlarmScheduler;
import com.amjad.dailytrack.utils.AlarmStorage;

import java.util.ArrayList;
import java.util.List;

public class AlarmFragment extends Fragment {

    private RecyclerView rvAlarm;
    private AlarmAdapter alarmAdapter;
    private List<Alarmitem> alarmList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_alarm, container, false);

        rvAlarm = view.findViewById(R.id.rvAlarm);
        ImageButton btnAdd = view.findViewById(R.id.btnAdd);
        ImageButton btnMenu = view.findViewById(R.id.btnMenu);

        loadAlarmsFromStorage();

        alarmAdapter = new AlarmAdapter(requireContext(), alarmList,
                new AlarmAdapter.AlarmListener() {

                    @Override
                    public void onToggleChanged(int position, boolean isEnabled) {
                        if (position >= 0 && position < alarmList.size()) {
                            Alarmitem item = alarmList.get(position);
                            item.setEnabled(isEnabled);

                            if (isEnabled) {
                                AlarmScheduler.schedule(requireContext(), item, item.getRequestCode());
                            } else {
                                AlarmScheduler.cancel(requireContext(), item.getRequestCode());
                            }

                            String time = item.getTime();
                            String msg = time + " alarm " + (isEnabled ? "enabled" : "disabled");
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();

                            saveAlarms();
                        }
                    }
                    @Override
                    public void onAlarmLongPress(int position) {
                        confirmAndDelete(position);
                    }
                });

        rvAlarm.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvAlarm.setAdapter(alarmAdapter);

        DefaultItemAnimator itemAnimator = new DefaultItemAnimator();

        itemAnimator.setSupportsChangeAnimations(false);
        rvAlarm.setItemAnimator(itemAnimator);

        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;

                deleteAlarm(position);
            }

            @Override
            public void onChildDraw(@NonNull android.graphics.Canvas c,
                                    @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY, int actionState,
                                    boolean isCurrentlyActive) {

                View itemView = viewHolder.itemView;

                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    android.graphics.Paint paint = new android.graphics.Paint();
                    paint.setColor(android.graphics.Color.parseColor("#D32F2F"));

                    android.graphics.RectF background;
                    if (dX > 0) {
                        background = new android.graphics.RectF(
                                itemView.getLeft(), itemView.getTop(),
                                itemView.getLeft() + dX, itemView.getBottom());
                    } else {
                        background = new android.graphics.RectF(
                                itemView.getRight() + dX, itemView.getTop(),
                                itemView.getRight(), itemView.getBottom());
                    }
                    c.drawRect(background, paint);
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }

            @Override
            public void clearView(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder) {
                super.clearView(recyclerView, viewHolder);
                viewHolder.itemView.setTranslationX(0f);
                viewHolder.itemView.setAlpha(1f);
            }
        };

        new ItemTouchHelper(swipeCallback).attachToRecyclerView(rvAlarm);

        btnAdd.setOnClickListener(v -> showAddAlarmDialog());
        btnMenu.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Menu options coming soon", Toast.LENGTH_SHORT).show());

        return view;
    }
    private void confirmAndDelete(int position) {
        if (position < 0 || position >= alarmList.size()) return;
        Alarmitem item = alarmList.get(position);
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete alarm")
                .setMessage("Delete " + item.getTime() + "?")
                .setPositiveButton("Delete", (d, w) -> deleteAlarm(position))
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void deleteAlarm(int position) {
        if (position < 0 || position >= alarmList.size()) return;
        Alarmitem item = alarmList.get(position);

        AlarmScheduler.cancel(requireContext(), item.getRequestCode());
        alarmList.remove(position);
        alarmAdapter.notifyItemRemoved(position);
        alarmAdapter.notifyItemRangeChanged(position, alarmList.size());

        Toast.makeText(requireContext(), "Alarm deleted", Toast.LENGTH_SHORT).show();
        saveAlarms();
    }
    private void loadAlarmsFromStorage() {
        alarmList = AlarmStorage.loadAlarms(requireContext());

        if (alarmList.isEmpty()) {
            addSeedItem(new Alarmitem("05:30", "Wed, 26 Jun", false));
            addSeedItem(new Alarmitem("06:00",
                    new boolean[]{true, true, true, true, true, false, false}, true));
            addSeedItem(new Alarmitem("11:40",
                    new boolean[]{true, true, true, true, true, true, true}, true));
            addSeedItem(new Alarmitem("14:00", "Thu, 27 Jun", true));
            addSeedItem(new Alarmitem("21:30",
                    new boolean[]{false, true, false, true, false, true, false}, false));
            saveAlarms();
        } else {
            for (Alarmitem item : alarmList) {
                if (item.isEnabled()) {
                    AlarmScheduler.schedule(requireContext(), item, item.getRequestCode());
                }
            }
        }
    }

    private void saveAlarms() {
        AlarmStorage.saveAlarms(requireContext(), alarmList);
    }

    private void addSeedItem(Alarmitem item) {
        alarmList.add(item);
        if (item.isEnabled()) {
            AlarmScheduler.schedule(requireContext(), item, item.getRequestCode());
        }
    }
    private void showAddAlarmDialog() {
        java.util.Calendar now = java.util.Calendar.getInstance();
        int currentHour = now.get(java.util.Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(java.util.Calendar.MINUTE);

        android.app.TimePickerDialog timePickerDialog = new android.app.TimePickerDialog(
                requireContext(),
                (view, hourOfDay, minute) -> {
                    String selectedTime = String.format(java.util.Locale.getDefault(),
                            "%02d:%02d", hourOfDay, minute);
                    showDaySelectionDialog(selectedTime);
                },
                currentHour,
                currentMinute,
                false
        );
        timePickerDialog.setTitle("Select Alarm Time");
        timePickerDialog.show();
    }
    private void showDaySelectionDialog(String time) {
        String[] dayOptions = {"Weekdays (Mon-Fri)", "Weekends (Sat-Sun)", "Every day", "One-time alarm"};

        new AlertDialog.Builder(requireContext())
                .setTitle("Select schedule for " + time)
                .setItems(dayOptions, (dialog, which) -> {
                    Alarmitem newAlarm;
                    switch (which) {
                        case 0:
                            newAlarm = new Alarmitem(time,
                                    new boolean[]{true, true, true, true, true, false, false}, true);
                            break;
                        case 1:
                            newAlarm = new Alarmitem(time,
                                    new boolean[]{false, false, false, false, false, true, true}, true);
                            break;
                        case 2:
                            newAlarm = new Alarmitem(time,
                                    new boolean[]{true, true, true, true, true, true, true}, true);
                            break;
                        case 3:
                        default:
                            newAlarm = new Alarmitem(time, "Today", true);
                            break;
                    }

                    alarmList.add(newAlarm);
                    int position = alarmList.size() - 1;

                    if (newAlarm.isEnabled()) {
                        AlarmScheduler.schedule(requireContext(), newAlarm, newAlarm.getRequestCode());
                    }

                    alarmAdapter.notifyItemInserted(position);
                    rvAlarm.smoothScrollToPosition(position);

                    Toast.makeText(requireContext(),
                            "Alarm added for " + time, Toast.LENGTH_SHORT).show();

                    saveAlarms();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}