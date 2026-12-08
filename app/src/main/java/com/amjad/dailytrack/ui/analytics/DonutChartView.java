package com.amjad.dailytrack.ui.analytics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class DonutChartView extends View {

    private float[] values = new float[0];
    private int[] colors = new int[0];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public DonutChartView(Context c) {
        super(c);
        init();
    }

    public DonutChartView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        paint.setStyle(Paint.Style.STROKE);
    }

    public void setData(float[] values, int[] colors) {
        this.values = values;
        this.colors = colors;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float stroke = getResources().getDisplayMetrics().density * 20f;
        paint.setStrokeWidth(stroke);

        float size = Math.min(getWidth(), getHeight());
        float left = (getWidth() - size) / 2f + stroke / 2f;
        float top = (getHeight() - size) / 2f + stroke / 2f;
        rect.set(left, top, left + size - stroke, top + size - stroke);

        float total = 0f;
        int segments = 0;
        for (float v : values) {
            total += v;
            if (v > 0) segments++;
        }
        if (total <= 0f) {
            paint.setColor(0xFFECE9F6);
            canvas.drawArc(rect, 0, 360, false, paint);
            return;
        }
        float gap = segments > 1 ? 3f : 0f;
        float start = -90f;
        for (int i = 0; i < values.length; i++) {
            if (values[i] <= 0f) continue;
            float sweep = values[i] / total * 360f;
            paint.setColor(colors[i]);
            canvas.drawArc(rect, start + gap / 2f, Math.max(sweep - gap, 0.5f), false, paint);
            start += sweep;
        }
    }
}