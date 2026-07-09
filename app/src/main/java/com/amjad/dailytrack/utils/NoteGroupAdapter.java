package com.amjad.dailytrack.utils;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.model.CheckItem;
import com.amjad.dailytrack.model.NoteGroup;

import java.util.ArrayList;

public class NoteGroupAdapter extends RecyclerView.Adapter<NoteGroupAdapter.GroupViewHolder> {

    private ArrayList<NoteGroup> groups;
    private Runnable onDataChanged;

    public NoteGroupAdapter(ArrayList<NoteGroup> groups, Runnable onDataChanged) {
        this.groups = groups;
        this.onDataChanged = onDataChanged;
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note_group, parent, false);
        return new GroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        NoteGroup group = groups.get(position);
        int total = group.items.size();
        int checked = group.getCheckedCount();

        holder.tvTitle.setText(group.title);
        holder.tvCount.setText(checked + "/" + total);

        int progress = total > 0 ? (checked * 100 / total) : 0;
        holder.progressBar.setProgress(progress);

        if (group.tag != null && !group.tag.isEmpty()) {
            holder.tvTag.setVisibility(View.VISIBLE);
            holder.tvTag.setText(group.tag);
        } else {
            holder.tvTag.setVisibility(View.GONE);
        }

        boolean isExpanded = group.isExpanded;

        holder.btnExpand.setOnClickListener(v -> {
            group.isExpanded = !group.isExpanded;
            notifyItemChanged(position);
        });

        holder.btnDelete.setOnClickListener(v -> {
            groups.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, groups.size());
            saveChanges();
        });

        holder.llItems.removeAllViews();

        if (isExpanded) {
            holder.btnExpand.setImageResource(android.R.drawable.arrow_up_float);
            for (int i = 0; i < total; i++) {
                addCheckItem(holder.llItems, group, i, position);
            }
        } else {
            holder.btnExpand.setImageResource(android.R.drawable.arrow_down_float);
            int showCount = Math.min(2, total);
            for (int i = 0; i < showCount; i++) {
                addCheckItem(holder.llItems, group, i, position);
            }
            if (total > 2) {
                TextView more = new TextView(holder.itemView.getContext());
                more.setText("+ " + (total - 2) + " more items  (tap ▼ to expand)");
                more.setTextSize(12);
                more.setTextColor(0xFF1A73E8);
                more.setPadding(8, 4, 0, 0);
                holder.llItems.addView(more);
            }
        }
    }

    private void addCheckItem(LinearLayout container, NoteGroup group, int index, int groupPosition) {
        View itemView = LayoutInflater.from(container.getContext())
                .inflate(R.layout.item_check, container, false);

        CheckBox checkBox = itemView.findViewById(R.id.checkbox_item);
        TextView tvText = itemView.findViewById(R.id.tv_item_text);

        CheckItem item = group.items.get(index);
        checkBox.setChecked(item.isChecked);
        tvText.setText(item.text);

        if (item.isChecked) {
            tvText.setPaintFlags(tvText.getPaintFlags() |
                    android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            tvText.setTextColor(0xFFAAAAAA);
        } else {
            tvText.setPaintFlags(tvText.getPaintFlags() &
                    (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
            tvText.setTextColor(0xFF333333);
        }

        checkBox.setOnCheckedChangeListener((btn, isChecked) -> {
            group.items.get(index).isChecked = isChecked;
            notifyItemChanged(groupPosition);
            saveChanges();
        });

        container.addView(itemView);
    }

    private void saveChanges() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    static class GroupViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCount, tvTag;
        ProgressBar progressBar;
        LinearLayout llItems;
        ImageButton btnExpand, btnDelete;

        GroupViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_group_title);
            tvCount = itemView.findViewById(R.id.tv_count);
            tvTag = itemView.findViewById(R.id.tv_tag);
            progressBar = itemView.findViewById(R.id.progress_bar);
            llItems = itemView.findViewById(R.id.ll_items);
            btnExpand = itemView.findViewById(R.id.btn_expand);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}