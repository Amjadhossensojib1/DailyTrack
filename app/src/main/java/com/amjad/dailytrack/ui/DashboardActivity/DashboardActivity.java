package com.amjad.dailytrack.ui.DashboardActivity;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.ui.taskFragment.TasksFragment;
import com.amjad.dailytrack.ui.alarmFragment.AlarmFragment;
import com.amjad.dailytrack.ui.homeFragment.HomeFragment;
import com.amjad.dailytrack.ui.timeFragment.TimerFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener{

    private BottomNavigationView bottomNavigationView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        bottomNavigationView
                = findViewById(R.id.bottomNavigationView);

        bottomNavigationView
                .setOnNavigationItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.home);

    }
    HomeFragment homeFragment = new HomeFragment();
    TasksFragment tasksFragment = new TasksFragment();
    AlarmFragment alarmFragment = new AlarmFragment();
    TimerFragment timerFragment = new TimerFragment();

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.home){
            loadFragment(homeFragment);
            return true;
        }else if (id == R.id.tasks){
            loadFragment(tasksFragment);
            return true;
        }else if (id == R.id.alarm){
            loadFragment(alarmFragment);
            return true;
        }else if (id == R.id.timer){
            loadFragment(timerFragment);
            return true;
        }
        return false;
    }
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.flFragment, fragment)
                .commit();
    }
}