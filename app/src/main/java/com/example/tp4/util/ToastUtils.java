package com.example.tp4.util;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.tp4.R;

public class ToastUtils {

    public static void showToast(Context context, String message) {
        if (context == null || message == null) return;

        Activity activity = null;
        if (context instanceof Activity) {
            activity = (Activity) context;
        }

        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            final Activity act = activity;
            act.runOnUiThread(() -> showCustomBannerToast(act, message));
        } else {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }

    public static void showToast(Context context, int resId) {
        if (context == null) return;
        showToast(context, context.getString(resId));
    }

    private static void showCustomBannerToast(Activity activity, String message) {
        try {
            ViewGroup decorView = (ViewGroup) activity.getWindow().getDecorView();
            View toastView = LayoutInflater.from(activity).inflate(R.layout.toast_custom, decorView, false);

            ImageView icon = toastView.findViewById(R.id.ivToastIcon);
            TextView text = toastView.findViewById(R.id.tvToastText);

            if (icon != null) {
                icon.setImageResource(R.drawable.illustration_carnet);
            }
            if (text != null) {
                text.setText(message);
            }

            decorView.addView(toastView);

            toastView.setAlpha(0f);
            toastView.setTranslationY(30f);
            toastView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(200)
                    .start();

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (toastView.getParent() != null) {
                    toastView.animate()
                            .alpha(0f)
                            .translationY(30f)
                            .setDuration(200)
                            .withEndAction(() -> {
                                if (toastView.getParent() != null) {
                                    ((ViewGroup) toastView.getParent()).removeView(toastView);
                                }
                            })
                            .start();
                }
            }, 2500);

            toastView.setOnClickListener(v -> {
                if (toastView.getParent() != null) {
                    ((ViewGroup) toastView.getParent()).removeView(toastView);
                }
            });

        } catch (Exception e) {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
        }
    }
}
