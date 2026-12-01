package com.volume.down;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final long AUTO_DISMISS_MS = 2200L;

    private AudioManager audioManager;
    private VerticalVolumeBar volumeBar;
    private SpeakerIconView speakerIcon;
    private TextView percentLabel;
    private LinearLayout pillContainer;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable dismissRunnable = this::animateOutAndFinish;

    private int maxVolume = 15;
    private int lastNonZeroVolume = 5;
    private boolean dismissing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) {
            finishQuietly();
            return;
        }

        maxVolume = Math.max(1, audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        buildOverlayUi();
        stepVolumeAndRefresh();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (audioManager != null) {
            dismissing = false;
            pillContainer.animate().cancel();
            pillContainer.setAlpha(1f);
            stepVolumeAndRefresh();
        }
    }

    private void buildOverlayUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.TRANSPARENT);
        root.setOnClickListener(v -> animateOutAndFinish());

        pillContainer = new LinearLayout(this);
        pillContainer.setOrientation(LinearLayout.VERTICAL);
        pillContainer.setGravity(Gravity.CENTER_HORIZONTAL);
        pillContainer.setClickable(true);
        pillContainer.setElevation(dp(12));

        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(0xE81C1F26);
        pillBg.setCornerRadius(dp(28));
        pillContainer.setBackground(pillBg);

        int padH = dp(10);
        int padV = dp(14);
        pillContainer.setPadding(padH, padV, padH, padV);

        percentLabel = new TextView(this);
        percentLabel.setTextColor(Color.WHITE);
        percentLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        percentLabel.setTypeface(Typeface.DEFAULT_BOLD);
        percentLabel.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        labelLp.bottomMargin = dp(10);
        pillContainer.addView(percentLabel, labelLp);

        volumeBar = new VerticalVolumeBar(this);
        volumeBar.setMaxVolume(maxVolume);
        volumeBar.setOnVolumeChangeListener(new VerticalVolumeBar.OnVolumeChangeListener() {
            @Override
            public void onVolumeChanged(int volume, boolean fromUser) {
                if (fromUser) {
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0);
                    if (volume > 0) lastNonZeroVolume = volume;
                    updateReadout(volume);
                }
            }

            @Override
            public void onDragStateChanged(boolean dragging) {
                if (dragging) {
                    handler.removeCallbacks(dismissRunnable);
                } else {
                    scheduleAutoDismiss();
                }
            }
        });
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(34), dp(170));
        pillContainer.addView(volumeBar, barLp);

        speakerIcon = new SpeakerIconView(this);
        speakerIcon.setOnClickListener(v -> {
            int cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int target = (cur > 0) ? 0 : Math.max(1, lastNonZeroVolume);
            if (cur > 0) lastNonZeroVolume = cur;
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
            updateReadout(target);
            scheduleAutoDismiss();
        });
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(26), dp(26));
        iconLp.topMargin = dp(12);
        pillContainer.addView(speakerIcon, iconLp);

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                dp(58),
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL
        );
        pillLp.rightMargin = dp(16);
        root.addView(pillContainer, pillLp);

        setContentView(root);

        pillContainer.setAlpha(0f);
        pillContainer.setTranslationX(dp(18));
        pillContainer.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(130)
                .start();
    }

    private void stepVolumeAndRefresh() {
        // Flag 0 suppresses the stock Android/MIUI slider so only our custom slider appears
        audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_LOWER,
                0
        );
        int current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        if (current > 0) lastNonZeroVolume = current;
        updateReadout(current);
        scheduleAutoDismiss();
    }

    private void updateReadout(int volume) {
        volumeBar.setCurrentVolume(volume);
        int pct = Math.round((volume * 100f) / maxVolume);
        percentLabel.setText(pct + "%");
        speakerIcon.setMuted(volume == 0);
    }

    private void scheduleAutoDismiss() {
        handler.removeCallbacks(dismissRunnable);
        handler.postDelayed(dismissRunnable, AUTO_DISMISS_MS);
    }

    private void animateOutAndFinish() {
        if (dismissing) return;
        dismissing = true;
        handler.removeCallbacks(dismissRunnable);
        if (pillContainer != null) {
            pillContainer.animate()
                    .alpha(0f)
                    .translationX(dp(18))
                    .setDuration(150)
                    .withEndAction(this::finishQuietly)
                    .start();
        } else {
            finishQuietly();
        }
    }

    @SuppressWarnings("deprecation")
    private void finishQuietly() {
        finish();
        overridePendingTransition(0, 0);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(dismissRunnable);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }
}
