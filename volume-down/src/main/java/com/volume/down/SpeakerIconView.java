package com.volume.down;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

public class SpeakerIconView extends View {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path speakerPath = new Path();
    private boolean muted = false;

    public SpeakerIconView(Context context) {
        super(context);
        fillPaint.setColor(Color.WHITE);
        fillPaint.setStyle(Paint.Style.FILL);

        strokePaint.setColor(Color.WHITE);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setMuted(boolean muted) {
        if (this.muted != muted) {
            this.muted = muted;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float s = Math.min(w, h) / 24f;
        float ox = (w - 24f * s) / 2f;
        float oy = (h - 24f * s) / 2f;

        speakerPath.reset();
        speakerPath.moveTo(ox + 3f * s, oy + 9f * s);
        speakerPath.lineTo(ox + 7f * s, oy + 9f * s);
        speakerPath.lineTo(ox + 12f * s, oy + 4.5f * s);
        speakerPath.lineTo(ox + 12f * s, oy + 19.5f * s);
        speakerPath.lineTo(ox + 7f * s, oy + 15f * s);
        speakerPath.lineTo(ox + 3f * s, oy + 15f * s);
        speakerPath.close();
        canvas.drawPath(speakerPath, fillPaint);

        strokePaint.setStrokeWidth(1.9f * s);
        if (muted) {
            canvas.drawLine(ox + 15.5f * s, oy + 9.2f * s, ox + 20.5f * s, oy + 14.8f * s, strokePaint);
            canvas.drawLine(ox + 20.5f * s, oy + 9.2f * s, ox + 15.5f * s, oy + 14.8f * s, strokePaint);
        } else {
            canvas.drawArc(
                    ox + 12.5f * s, oy + 8.5f * s,
                    ox + 17.5f * s, oy + 15.5f * s,
                    -45f, 90f, false, strokePaint
            );
            canvas.drawArc(
                    ox + 14f * s, oy + 5.5f * s,
                    ox + 21f * s, oy + 18.5f * s,
                    -45f, 90f, false, strokePaint
            );
        }
    }
}
