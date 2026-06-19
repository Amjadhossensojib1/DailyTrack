package com.amjad.dailytrack.ui.timeFragment;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class CircularTimerView extends View {

    private Paint tickPaint;
    private Paint trackPaint;
    private Paint progressPaint;
    private Paint centerShadowPaint;
    private Paint centerPaint;

    private float progress = 1f;

    public CircularTimerView(Context context) {
        super(context);
        init();
    }

    public CircularTimerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularTimerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        setLayerType(LAYER_TYPE_SOFTWARE, null);

        tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tickPaint.setColor(Color.parseColor("#B4BBC7"));
        tickPaint.setStrokeCap(Paint.Cap.ROUND);

        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(22f);
        trackPaint.setColor(Color.parseColor("#E8EAEE"));

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(22f);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(Color.parseColor("#FF2B75"));

        centerShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerShadowPaint.setColor(Color.WHITE);
        centerShadowPaint.setShadowLayer(
                25f,
                0f,
                8f,
                0x22000000
        );

        centerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerPaint.setColor(Color.parseColor("#F8F8FA"));
    }

    public void setProgress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;

        float outerRadius = Math.min(cx, cy) - 10f;

        for (int i = 0; i < 120; i++) {

            float angle =
                    (float) Math.toRadians(i * 3);

            boolean major =
                    i % 5 == 0;

            float start =
                    outerRadius - (major ? 18f : 10f);

            float end = outerRadius;

            tickPaint.setStrokeWidth(
                    major ? 3f : 1.4f
            );

            canvas.drawLine(
                    cx + (float) Math.cos(angle) * start,
                    cy + (float) Math.sin(angle) * start,
                    cx + (float) Math.cos(angle) * end,
                    cy + (float) Math.sin(angle) * end,
                    tickPaint
            );
        }

        float ringRadius = outerRadius - 38f;

        canvas.drawCircle(
                cx,
                cy,
                ringRadius,
                trackPaint
        );

        RectF rect = new RectF(
                cx - ringRadius,
                cy - ringRadius,
                cx + ringRadius,
                cy + ringRadius
        );

        canvas.drawArc(
                rect,
                -90,
                360f * progress,
                false,
                progressPaint
        );

        canvas.drawCircle(
                cx,
                cy,
                ringRadius - 24f,
                centerShadowPaint
        );

        canvas.drawCircle(
                cx,
                cy,
                ringRadius - 28f,
                centerPaint
        );
    }

}
