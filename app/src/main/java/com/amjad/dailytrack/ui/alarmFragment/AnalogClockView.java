package com.amjad.dailytrack.ui.alarmFragment;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.Calendar;

public class AnalogClockView extends View {

    private Paint paintTick, paintHour, paintMinute, paintCenter;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isAttached = false;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (isAttached) {
                invalidate();
                handler.postDelayed(this, 1000);
            }
        }
    };

    public AnalogClockView(Context ctx) {
        super(ctx);
        init();
    }

    public AnalogClockView(Context ctx, AttributeSet a) {
        super(ctx, a);
        init();
    }

    public AnalogClockView(Context ctx, AttributeSet a, int s) {
        super(ctx, a, s);
        init();
    }

    private void init() {
        paintTick = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintTick.setStyle(Paint.Style.STROKE);
        paintTick.setColor(0xFF888888);
        paintTick.setStrokeCap(Paint.Cap.ROUND);

        paintHour = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintHour.setStyle(Paint.Style.STROKE);
        paintHour.setColor(0xFF1A1A1A);
        paintHour.setStrokeWidth(9f);
        paintHour.setStrokeCap(Paint.Cap.ROUND);

        paintMinute = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintMinute.setStyle(Paint.Style.STROKE);
        paintMinute.setColor(0xFF1A1A1A);
        paintMinute.setStrokeWidth(5f);
        paintMinute.setStrokeCap(Paint.Cap.ROUND);

        paintCenter = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCenter.setStyle(Paint.Style.FILL);
        paintCenter.setColor(0xFF1A1A1A);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        isAttached = true;
        handler.post(ticker);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        isAttached = false;
        handler.removeCallbacks(ticker);
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onVisibilityChanged(@NonNull View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility == VISIBLE && isAttached) {
            handler.post(ticker);
        } else {
            handler.removeCallbacks(ticker);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(cx, cy) - 10f;

        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30 - 90);
            boolean isQuarter = (i % 3 == 0);
            float outer = radius - 4f;
            float inner = isQuarter ? radius - 20f : radius - 12f;
            paintTick.setStrokeWidth(isQuarter ? 3f : 2f);
            canvas.drawLine(
                    cx + (float) Math.cos(angle) * inner,
                    cy + (float) Math.sin(angle) * inner,
                    cx + (float) Math.cos(angle) * outer,
                    cy + (float) Math.sin(angle) * outer,
                    paintTick);
        }

        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        int second = cal.get(Calendar.SECOND);

        int hour12 = hour % 12;
        if (hour12 == 0) hour12 = 12;

        float mAngle = (float) ((minute + second / 60.0) / 60.0 * 360 - 90);
        canvas.drawLine(
                cx - (float) Math.cos(Math.toRadians(mAngle)) * (radius * 0.12f),
                cy - (float) Math.sin(Math.toRadians(mAngle)) * (radius * 0.12f),
                cx + (float) Math.cos(Math.toRadians(mAngle)) * (radius * 0.72f),
                cy + (float) Math.sin(Math.toRadians(mAngle)) * (radius * 0.72f),
                paintMinute);

        float hAngle = (float) ((hour12 + minute / 60.0) / 12.0 * 360 - 90);
        canvas.drawLine(
                cx - (float) Math.cos(Math.toRadians(hAngle)) * (radius * 0.10f),
                cy - (float) Math.sin(Math.toRadians(hAngle)) * (radius * 0.10f),
                cx + (float) Math.cos(Math.toRadians(hAngle)) * (radius * 0.50f),
                cy + (float) Math.sin(Math.toRadians(hAngle)) * (radius * 0.50f),
                paintHour);

        canvas.drawCircle(cx, cy, 7f, paintCenter);
    }
}