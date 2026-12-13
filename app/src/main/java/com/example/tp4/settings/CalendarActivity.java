package com.example.tp4.settings;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tp4.R;
import com.example.tp4.data.SessionManager;
import com.example.tp4.util.BottomNavHelper;

public class CalendarActivity extends AppCompatActivity {

    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        SessionManager sessionManager = new SessionManager(this);
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            userId = sessionManager.getUserId();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userId == -1) {
            userId = new SessionManager(this).getUserId();
        }
        BottomNavHelper.setup(this, userId, R.id.nav_calendar);
    }
}
