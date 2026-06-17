package com.amjad.dailytrack.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // ফোন restart হওয়ার পর এখানে saved alarm গুলো
            // আবার AlarmScheduler.schedule() দিয়ে re-schedule করতে হবে।
            // এখনো alarm list কোথাও persist (SharedPreferences/Room) করা হয়নি,
            // তাই এই মুহূর্তে এই receiver শুধু placeholder।
        }
    }
}