package com.amjad.dailytrack.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.amjad.dailytrack.model.Alarmitem;
import com.amjad.dailytrack.utils.AlarmScheduler;
import com.amjad.dailytrack.utils.AlarmStorage;

import java.util.List;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            List<Alarmitem> alarms = AlarmStorage.loadAlarms(context);
            for (Alarmitem item : alarms) {
                if (item.isEnabled()) {
                    AlarmScheduler.schedule(context, item, item.getRequestCode());
                }
            }
        }
    }
}