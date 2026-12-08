package com.amjad.dailytrack.ui.luancherActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.amjad.dailytrack.ui.DashboardActivity.DashboardActivity;
import com.amjad.dailytrack.R;

public class LuancherActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_luancher);

        Handler handler = new Handler();
        Runnable r = new Runnable() {
            public void run() {
                startActivity(new Intent(LuancherActivity.this, DashboardActivity.class));
                finish();
            }
        };
        handler.postDelayed(r, 1000);

    }
}