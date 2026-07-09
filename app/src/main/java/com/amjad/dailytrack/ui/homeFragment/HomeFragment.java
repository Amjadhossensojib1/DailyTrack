package com.amjad.dailytrack.ui.homeFragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextSwitcher;
import android.widget.TextView;
import android.widget.ViewSwitcher;
import android.graphics.Typeface;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.app.AlertDialog;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.model.CheckItem;
import com.amjad.dailytrack.model.NoteGroup;
import com.amjad.dailytrack.utils.NoteGroupAdapter;
import com.amjad.dailytrack.utils.NoteStorage;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private TextSwitcher textSwitcher;
    private Handler handler;
    private Runnable runnable;
    private int currentIndex = 0;
    private View dot1, dot2, dot3, dot4;

    private ArrayList<NoteGroup> groupList = new ArrayList<>();
    private NoteGroupAdapter groupAdapter;
    private ArrayList<String> slideTexts = new ArrayList<>();

    public HomeFragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dot1 = view.findViewById(R.id.dot1);
        dot2 = view.findViewById(R.id.dot2);
        dot3 = view.findViewById(R.id.dot3);
        dot4 = view.findViewById(R.id.dot4);

        slideTexts.add("🌟 Believe in yourself and all that you are. You are stronger than you think.");
        slideTexts.add("💪 Success doesn't come from what you do occasionally, it comes from what you do consistently.");
        slideTexts.add("🔥 Push yourself because no one else is going to do it for you.");
        slideTexts.add("🚀 Dream big, work hard, stay focused, and surround yourself with good people.");
        slideTexts.add("🎯 Your future is created by what you do today, not tomorrow.");
        slideTexts.add("🌈 Difficult roads often lead to beautiful destinations.");
        slideTexts.add("🏆 Great things never come from comfort zones.");
        slideTexts.add("⭐ Don't stop when you're tired. Stop when you're done.");
        slideTexts.add("🌱 Small progress is still progress. Keep moving forward.");
        slideTexts.add("💎 Every expert was once a beginner. Keep learning and growing.");
        slideTexts.add("⚡ Success is the sum of small efforts repeated day after day.");
        slideTexts.add("🌞 Wake up with determination and go to bed with satisfaction.");
        slideTexts.add("🎖️ Hard work beats talent when talent doesn't work hard.");
        slideTexts.add("🚴 Keep going. Everything you need will come to you at the right time.");
        slideTexts.add("🦅 Challenges are what make life interesting, overcoming them makes life meaningful.");
        slideTexts.add("🏅 Believe you can and you're halfway there.");
        slideTexts.add("🌠 Never give up. Great things take time.");
        slideTexts.add("🔥 The pain you feel today will be the strength you feel tomorrow.");
        slideTexts.add("🚀 Focus on your goal, not on the obstacles.");
        slideTexts.add("💪 Be stronger than your excuses.");

        loadGroupsFromStorage();

        setupTextSwitcher(view);
        setupRecyclerView(view);
        setupAddButton(view);

        return view;
    }

    private void loadGroupsFromStorage() {
        groupList = NoteStorage.loadGroups(getContext());

        if (groupList.isEmpty()) {
            NoteGroup g1 = new NoteGroup("Shopping", "");
            g1.items.add(new CheckItem("Eggs", false));
            g1.items.add(new CheckItem("Milk", false));
            g1.items.add(new CheckItem("Bread", true));
            g1.items.add(new CheckItem("Butter", false));
            groupList.add(g1);

            NoteGroup g2 = new NoteGroup("Things for Gym", "Personal");
            g2.items.add(new CheckItem("New running shoes", true));
            g2.items.add(new CheckItem("Buy new treadmill", false));
            groupList.add(g2);

            NoteGroup g3 = new NoteGroup("Projects @ Work", "Work");
            g3.items.add(new CheckItem("Submit final review for Sprint-1", true));
            g3.items.add(new CheckItem("Discuss improvement to Product #2", true));
            g3.items.add(new CheckItem("Upgrade mouse at work", false));
            g3.items.add(new CheckItem("Team meeting notes", false));
            groupList.add(g3);

            NoteStorage.saveGroups(getContext(), groupList);
        }
    }

    private void setupTextSwitcher(View view) {
        textSwitcher = view.findViewById(R.id.textSwitcher1);

        textSwitcher.setInAnimation(AnimationUtils.loadAnimation(getContext(), android.R.anim.slide_in_left));
        textSwitcher.setOutAnimation(AnimationUtils.loadAnimation(getContext(), android.R.anim.slide_out_right));

        textSwitcher.setFactory(() -> {
            TextView textView = new TextView(getContext());
            textView.setTextSize(16);
            textView.setGravity(Gravity.CENTER);
            textView.setTextColor(0xFFFFFFFF);
            textView.setTypeface(null, Typeface.BOLD);
            textView.setPadding(8, 8, 8, 8);
            textView.setLineSpacing(6f, 1f);
            return textView;
        });

        textSwitcher.setText(slideTexts.get(currentIndex));
        updateDots();

        handler = new Handler(Looper.getMainLooper());
        runnable = new Runnable() {
            @Override
            public void run() {
                currentIndex = (currentIndex + 1) % slideTexts.size();
                textSwitcher.setText(slideTexts.get(currentIndex));
                updateDots();
                handler.postDelayed(this, 5000);
            }
        };
        handler.postDelayed(runnable, 4000);
    }

    private void setupRecyclerView(View view) {
        RecyclerView rv = view.findViewById(R.id.rv_notes);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        groupAdapter = new NoteGroupAdapter(groupList, this::saveGroups);
        rv.setAdapter(groupAdapter);
    }

    private void saveGroups() {
        NoteStorage.saveGroups(getContext(), groupList);
    }

    private void setupAddButton(View view) {
        FloatingActionButton btnAdd = view.findViewById(R.id.btn_add_note);
        btnAdd.setOnClickListener(v -> showAddGroupDialog());
    }

    private void showAddGroupDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("➕ New Note Group");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etTitle = new EditText(getContext());
        etTitle.setHint("Group title (e.g. Shopping)");
        layout.addView(etTitle);

        EditText etItems = new EditText(getContext());
        etItems.setHint("Items (one per line)");
        etItems.setMinLines(3);
        layout.addView(etItems);

        EditText etTag = new EditText(getContext());
        etTag.setHint("Tag (e.g. Personal, Work) - optional");
        layout.addView(etTag);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String itemsRaw = etItems.getText().toString().trim();
            String tag = etTag.getText().toString().trim();

            if (!title.isEmpty()) {
                NoteGroup group = new NoteGroup(title, tag);
                String[] lines = itemsRaw.split("\n");
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        group.items.add(new CheckItem(line.trim(), false));
                    }
                }
                groupList.add(0, group);
                groupAdapter.notifyItemInserted(0);

                slideTexts.add("📝 " + title);

                saveGroups();
            }
        });

        builder.setNegativeButton("Cancel", (d, w) -> d.dismiss());
        builder.show();
    }

    private void updateDots() {
        View[] dots = {dot1, dot2, dot3, dot4};
        for (int i = 0; i < dots.length; i++) {
            dots[i].setBackgroundResource(
                    i == (currentIndex % 4) ? R.drawable.dot_active : R.drawable.dot_inactive
            );
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (handler != null) handler.removeCallbacks(runnable);
    }
}