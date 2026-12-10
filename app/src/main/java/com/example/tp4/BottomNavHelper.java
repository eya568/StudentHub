package com.example.tp4;

import android.app.Activity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class BottomNavHelper {

    private BottomNavHelper() {}

    public static void setup(Activity activity, int userId, int selectedItemId) {
        BottomNavigationView nav = activity.findViewById(R.id.bottomNav);
        if (nav == null) return;

        nav.setSelectedItemId(selectedItemId);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == selectedItemId) {
                return true;
            }

            Class<?> target;
            if (id == R.id.nav_home) {
                target = HomeActivity.class;
            } else if (id == R.id.nav_calendar) {
                target = CalendarActivity.class;
            } else if (id == R.id.nav_notes) {
                target = NotesActivity.class;
            } else if (id == R.id.nav_profile) {
                target = ProfileActivity.class;
            } else {
                return false;
            }

            Intent intent = new Intent(activity, target);
            intent.putExtra("USER_ID", userId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            activity.finish();
            return true;
        });
    }
}
