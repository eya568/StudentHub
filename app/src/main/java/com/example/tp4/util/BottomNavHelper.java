package com.example.tp4.util;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.tp4.R;
import com.example.tp4.data.SessionManager;
import com.example.tp4.home.HomeActivity;
import com.example.tp4.settings.CalendarActivity;
import com.example.tp4.settings.NotesActivity;
import com.example.tp4.settings.ProfileActivity;

public final class BottomNavHelper {

    private BottomNavHelper() {}

    public static void setup(Activity activity, int userId, int selectedItemId) {
        BottomNavigationView nav = activity.findViewById(R.id.bottomNav);
        if (nav == null) {
            View container = activity.findViewById(R.id.bottomNavContainer);
            if (container != null) {
                nav = container.findViewById(R.id.bottomNav);
            }
        }
        if (nav == null) return;

        if (userId == -1) {
            SessionManager sm = new SessionManager(activity);
            userId = sm.getUserId();
        }
        final int finalUserId = userId;

        nav.setOnItemSelectedListener(null);
        nav.setOnItemReselectedListener(null);

        if (nav.getSelectedItemId() != selectedItemId) {
            nav.setSelectedItemId(selectedItemId);
        }

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == selectedItemId && (activity instanceof HomeActivity || id != R.id.nav_home)) {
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
            intent.putExtra("USER_ID", finalUserId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);

            if (!(activity instanceof HomeActivity)) {
                activity.finish();
            }

            return true;
        });
    }
}
