package com.amjad.dailytrack.ui.analytics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.Locale;

public class BarChartView extends View {

    private float[] values = new float[0];
    private String[] labels = new String[0];
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final float density;

    public BarChartView(Context c) {
        this(c, null);
    }

    public BarChartView(Context c, AttributeSet a) {
        super(c, a);
        density = getResources().getDisplayMetrics().density;
        barPaint.setColor(0xFF6C4CF5);
        linePaint.setColor(0xFFECE9F6);
        linePaint.setStrokeWidth(density);
        textPaint.setColor(0xFF7B7894);
        textPaint.setTextSize(11f * getResources().getDisplayMetrics().scaledDensity);
    }
    public void setData(float[] values, String[] labels) {
        this.values = values;
        this.labels = labels;
        invalidate();
    }
    private float dp(float v) {
        return v * density;
    }
    private String fmt(float v) {
        return (v == (int) v ? String.valueOf((int) v)
                : String.format(Locale.US, "%.1f", v)) + "h";
    }
    @Override
    protected void onDraw(Canvas canvas) {
        int n = values.length;
        if (n == 0) return;

        float left = dp(34), right = getWidth() - dp(4);
        float top = dp(8), bottom = getHeight() - dp(24);

        float maxV = 0f;
        for (float v : values) maxV = Math.max(maxV, v);
        float axisMax = Math.max(5f, (float) Math.ceil(maxV / 5f) * 5f);

        float[] marks = {0f, axisMax / 2f, axisMax};
        textPaint.setTextAlign(Paint.Align.RIGHT);
        for (float m : marks) {
            float y = bottom - (m / axisMax) * (bottom - top);
            canvas.drawLine(left, y, right, y, linePaint);
            canvas.drawText(fmt(m), left - dp(6), y + dp(4), textPaint);
        }

        float slot = (right - left) / n;
        float barW = Math.min(slot * 0.5f, dp(18));
        float r = dp(4);
        textPaint.setTextAlign(Paint.Align.CENTER);

        for (int i = 0; i < n; i++) {
            float cx = left + slot * i + slot / 2f;
            if (values[i] > 0f) {
                float h = values[i] / axisMax * (bottom - top);
                rect.set(cx - barW / 2f, bottom - h, cx + barW / 2f, bottom);
                path.reset();
                path.addRoundRect(rect, new float[]{r, r, r, r, 0, 0, 0, 0}, Path.Direction.CW);
                canvas.drawPath(path, barPaint);
            }
            if (i < labels.length) {
                canvas.drawText(labels[i], cx, getHeight() - dp(6), textPaint);
            }
        }
    }
}