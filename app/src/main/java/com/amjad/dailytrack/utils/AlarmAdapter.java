package com.amjad.dailytrack.utils;

import android.content.Context;
import android.graphics.Color;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.model.Alarmitem;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AlarmAdapter extends RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder> {

    private static final String[] DAY_LETTERS = {"M", "T", "W", "T", "F", "S", "S"};
    private static final String DAYS_STRING = "M T W T F S S";
    private static final int COLOR_ACTIVE = Color.parseColor("#D32F2F");
    private static final int COLOR_INACTIVE = Color.parseColor("#BBBBBB");

    public interface AlarmListener {
        void onToggleChanged(int position, boolean isEnabled);
        void onAlarmLongPress(int position);
    }

    private final Context context;
    private final List<Alarmitem> items;
    private final AlarmListener listener;

    public AlarmAdapter(Context context, List<Alarmitem> items, AlarmListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
        setHasStableIds(true);
    }

    @NonNull
    @Override
    public AlarmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_alarm, parent, false);
        return new AlarmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlarmViewHolder holder, int position) {
        Alarmitem alarm = items.get(position);

        holder.tvTime.setText(formatTo12Hour(alarm.getTime()));
        holder.tvTime.setAlpha(alarm.isEnabled() ? 1.0f : 0.4f);

        if (alarm.isRepeating()) {
            holder.tvDays.setText(buildDaySpan(alarm.getDays(), alarm.isEnabled()));
        } else {
            String label = alarm.getDateLabel();
            if (label == null || label.isEmpty()) {
                label = "One-time";
            }
            holder.tvDays.setText(label);
            holder.tvDays.setTextColor(Color.parseColor("#888888"));
        }

        holder.switchAlarm.setOnCheckedChangeListener(null);
        holder.switchAlarm.setChecked(alarm.isEnabled());
        holder.switchAlarm.setOnCheckedChangeListener((btn, isChecked) -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            Alarmitem item = items.get(pos);
            item.setEnabled(isChecked);
            holder.tvTime.setAlpha(isChecked ? 1.0f : 0.4f);

            if (item.isRepeating()) {
                holder.tvDays.setText(buildDaySpan(item.getDays(), isChecked));
            }

            if (listener != null) {
                listener.onToggleChanged(pos, isChecked);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onAlarmLongPress(pos);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class AlarmViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvDays;
        Switch switchAlarm;

        AlarmViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvDays = itemView.findViewById(R.id.tvDays);
            switchAlarm = itemView.findViewById(R.id.switchAlarm);
        }
    }

    private SpannableString buildDaySpan(boolean[] days, boolean alarmEnabled) {
        SpannableString span = new SpannableString(DAYS_STRING);

        if (days != null) {
            for (int i = 0; i < Math.min(7, days.length); i++) {
                int start = i * 2;
                int color = (days[i] && alarmEnabled) ? COLOR_ACTIVE : COLOR_INACTIVE;
                span.setSpan(new ForegroundColorSpan(color), start, start + 1,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return span;
    }

    private String formatTo12Hour(String time24) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("HH:mm", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("h:mm a", Locale.getDefault());
            return output.format(input.parse(time24));
        } catch (Exception e) {
            return time24;
        }
    }
}