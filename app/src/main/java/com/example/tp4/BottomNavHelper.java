package com.example.tp4;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class BottomNavHelper {

    private static final String TAG = "BottomNavHelper";
    private BottomNavHelper() {}

    public static void setup(Activity activity, int userId, int selectedItemId) {
        Log.d(TAG, "setup() in " + activity.getClass().getSimpleName()
                + " | selectedItemId=" + selectedItemId);

        BottomNavigationView nav = activity.findViewById(R.id.bottomNav);
        if (nav == null) {
            View container = activity.findViewById(R.id.bottomNavContainer);
            if (container != null) nav = container.findViewById(R.id.bottomNav);
        }
        if (nav == null) {
            Log.e(TAG, "BottomNavigationView NOT FOUND in " + activity.getClass().getSimpleName());
            return;
        }
        Log.d(TAG, "BottomNavigationView found. Menu size=" + nav.getMenu().size());

        if (userId == -1) {
            SessionManager sm = new SessionManager(activity);
            userId = sm.getUserId();
        }
        final int finalUserId = userId;

        nav.setOnItemSelectedListener(null);
        nav.setOnItemReselectedListener(null);

        
        nav.setSelectedItemId(selectedItemId);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Log.d(TAG, "OnItemSelected id=" + id);

            if (id == selectedItemId) {
                return true;
            }

            Class<?> target;
            if (id == R.id.nav_home) target = HomeActivity.class;
            else if (id == R.id.nav_calendar) target = CalendarActivity.class;
            else if (id == R.id.nav_notes) target = NotesActivity.class;
            else if (id == R.id.nav_profile) target = ProfileActivity.class;
            else return false;

            Log.d(TAG, "Launching " + target.getSimpleName());
            try {
                Intent intent = new Intent(activity, target);
                intent.putExtra("USER_ID", finalUserId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
                activity.finish();
            } catch (Exception e) {
                Log.e(TAG, "startActivity failed", e);
            }
            return true;
        });

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Log.d(TAG, "CLICKED id=" + id + " (selected=" + selectedItemId + ")");
            if (id == selectedItemId) return true;

            Class<?> target;
            if (id == R.id.nav_home) target = HomeActivity.class;
            else if (id == R.id.nav_calendar) target = CalendarActivity.class;
            else if (id == R.id.nav_notes) target = NotesActivity.class;
            else if (id == R.id.nav_profile) target = ProfileActivity.class;
            else return false;

            Intent intent = new Intent(activity, target);
            intent.putExtra("USER_ID", finalUserId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            activity.finish();
            return true;
        });
    }
}