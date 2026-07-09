package com.amjad.dailytrack.ui.alarmringAcitivity;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.amjad.dailytrack.R;
import com.amjad.dailytrack.receiver.AlarmReceiver;

import java.util.Calendar;

public class AlarmRingActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private Vibrator vibrator;
    private String alarmTime;
    private int requestCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                            | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                            | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        }

        setContentView(R.layout.activity_alarm_ring);

        alarmTime = getIntent().getStringExtra("alarm_time");
        requestCode = getIntent().getIntExtra("request_code", -1);

        TextView tvTime = findViewById(R.id.tvRingTime);
        tvTime.setText(alarmTime != null ? alarmTime : "00:00");

        playAlarmSound();
        startVibration();

        Button btnDismiss = findViewById(R.id.btnDismiss);
        Button btnSnooze = findViewById(R.id.btnSnooze);

        btnDismiss.setOnClickListener(v -> stopAndFinish());
        btnSnooze.setOnClickListener(v -> snoozeAndFinish());
    }

    private void playAlarmSound() {
        try {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(this,
                    RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM));
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_ALARM);
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startVibration() {
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        long[] pattern = {0, 500, 500};
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
        } else {
            vibrator.vibrate(pattern, 0);
        }
    }

    private void snoozeAndFinish() {
        stopSoundAndVibration();

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        android.content.Intent intent = new android.content.Intent(this, AlarmReceiver.class);
        intent.putExtra("alarm_time", alarmTime);
        intent.putExtra("request_code", requestCode);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar snoozeTime = Calendar.getInstance();
        snoozeTime.add(Calendar.MINUTE, 5);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                    snoozeTime.getTimeInMillis(), pendingIntent);
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                    snoozeTime.getTimeInMillis(), pendingIntent);
        }

        finish();
    }
    private void stopSoundAndVibration() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (vibrator != null) vibrator.cancel();
    }

    private void stopAndFinish() {
        stopSoundAndVibration();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopSoundAndVibration();
    }
}