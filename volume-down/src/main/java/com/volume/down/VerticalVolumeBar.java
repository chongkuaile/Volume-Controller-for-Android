package com.volume.down;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

public class VerticalVolumeBar extends View {

    public interface OnVolumeChangeListener {
        void onVolumeChanged(int volume, boolean fromUser);
        void onDragStateChanged(boolean dragging);
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF trackRect = new RectF();

    private int maxVolume = 15;
    private int currentVolume = 0;
    private OnVolumeChangeListener listener;

    public VerticalVolumeBar(Context context) {
        super(context);
        trackPaint.setColor(0x38FFFFFF);
        fillPaint.setColor(Color.parseColor("#38BDF8"));
    }

    public void setOnVolumeChangeListener(OnVolumeChangeListener listener) {
        this.listener = listener;
    }

    public void setMaxVolume(int maxVolume) {
        this.maxVolume = Math.max(1, maxVolume);
        invalidate();
    }

    public void setCurrentVolume(int volume) {
        this.currentVolume = Math.max(0, Math.min(maxVolume, volume));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float radius = w / 2f;
        trackRect.set(0f, 0f, w, h);

        canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(trackRect, radius, radius, Path.Direction.CW);
        canvas.clipPath(clipPath);

        canvas.drawRect(trackRect, trackPaint);

        float ratio = (float) currentVolume / (float) maxVolume;
        float fillTop = h * (1f - ratio);
        if (ratio > 0f) {
            canvas.drawRect(0f, fillTop, w, h, fillPaint);
        }
        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                if (listener != null) listener.onDragStateChanged(true);
                updateFromTouch(event.getY());
                return true;
            case MotionEvent.ACTION_MOVE:
                updateFromTouch(event.getY());
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (listener != null) listener.onDragStateChanged(false);
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void updateFromTouch(float y) {
        float h = getHeight();
        if (h <= 0) return;
        float ratio = 1f - Math.max(0f, Math.min(1f, y / h));
        int newVol = Math.round(ratio * maxVolume);
        if (newVol != currentVolume) {
            currentVolume = newVol;
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            invalidate();
            if (listener != null) {
                listener.onVolumeChanged(currentVolume, true);
            }
        }
    }
}
