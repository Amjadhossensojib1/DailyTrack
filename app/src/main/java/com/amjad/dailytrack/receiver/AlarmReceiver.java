package com.amjad.dailytrack.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.amjad.dailytrack.ui.alarmringAcitivity.AlarmRingActivity;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String time = intent.getStringExtra("alarm_time");
        int requestCode = intent.getIntExtra("request_code", -1);

        Intent ringIntent = new Intent(context, AlarmRingActivity.class);
        ringIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ringIntent.putExtra("alarm_time", time);
        ringIntent.putExtra("request_code", requestCode);
        context.startActivity(ringIntent);
    }
}