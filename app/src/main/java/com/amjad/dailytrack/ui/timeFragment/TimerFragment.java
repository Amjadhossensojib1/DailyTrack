package com.amjad.dailytrack.ui.timeFragment;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.amjad.dailytrack.R;

import java.util.Locale;

public class TimerFragment extends Fragment {

    private NumberPicker pickerHour, pickerMinute, pickerSecond;
    private LinearLayout pickerGroup;
    private CircularTimerView circularTimer;
    private TextView tvCountdown;
    private Button btnStartPause, btnReset;

    private CountDownTimer countDownTimer;
    private long totalMillis = 0L;
    private long remainingMillis = 0L;
    private boolean isRunning = false;
    private boolean isPaused = false;

    public TimerFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timer, container, false);

        pickerHour = view.findViewById(R.id.pickerHour);
        pickerMinute = view.findViewById(R.id.pickerMinute);
        pickerSecond = view.findViewById(R.id.pickerSecond);
        pickerGroup = view.findViewById(R.id.pickerGroup);
        circularTimer = view.findViewById(R.id.circularTimer);
        tvCountdown = view.findViewById(R.id.tvCountdown);
        btnStartPause = view.findViewById(R.id.btnStartPause);
        btnReset = view.findViewById(R.id.btnReset);

        setupPickers();

        totalMillis = 5 * 60 * 1000L + 24 * 1000L;
        remainingMillis = totalMillis;
        updateCountdownText(remainingMillis);
        circularTimer.setProgress(1f);

        btnStartPause.setOnClickListener(v -> onStartPauseClicked());
        btnReset.setOnClickListener(v -> resetTimer());

        return view;
    }

    private void setupPickers() {
        pickerHour.setMinValue(0);
        pickerHour.setMaxValue(23);

        pickerMinute.setMinValue(0);
        pickerMinute.setMaxValue(59);
        pickerMinute.setValue(5);

        pickerSecond.setMinValue(0);
        pickerSecond.setMaxValue(59);
        pickerSecond.setValue(24);
    }

    private void onStartPauseClicked() {
        if (!isRunning) {
            if (!isPaused) {
                int h = pickerHour.getValue();
                int m = pickerMinute.getValue();
                int s = pickerSecond.getValue();
                totalMillis = ((h * 3600L) + (m * 60L) + s) * 1000L;

                if (totalMillis <= 0) return;
                remainingMillis = totalMillis;
            }
            startCountdown(remainingMillis);
        } else {
            pauseCountdown();
        }
    }

    private void startCountdown(long millis) {
        isRunning = true;
        isPaused = false;

        pickerGroup.setVisibility(View.GONE);
        btnStartPause.setText("Pause");

        countDownTimer = new CountDownTimer(millis, 200) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                updateCountdownText(millisUntilFinished);
                if (totalMillis > 0) {
                    circularTimer.setProgress((float) millisUntilFinished / totalMillis);
                }
            }

            @Override
            public void onFinish() {
                remainingMillis = 0;
                updateCountdownText(0);
                circularTimer.setProgress(0f);
                isRunning = false;
                isPaused = false;
                btnStartPause.setText("Start");
            }
        };
        countDownTimer.start();
    }

    private void pauseCountdown() {
        if (countDownTimer != null) countDownTimer.cancel();
        isRunning = false;
        isPaused = true;
        btnStartPause.setText("Resume");
    }

    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        isRunning = false;
        isPaused = false;
        remainingMillis = 0;
        totalMillis = 0;

        pickerGroup.setVisibility(View.VISIBLE);
        btnStartPause.setText("Start");
        tvCountdown.setText("00:00:00");
        circularTimer.setProgress(1f);
    }

    private void updateCountdownText(long millis) {
        int totalSeconds = (int) (millis / 1000);
        int h = totalSeconds / 3600;
        int m = (totalSeconds % 3600) / 60;
        int s = totalSeconds % 60;
        tvCountdown.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}