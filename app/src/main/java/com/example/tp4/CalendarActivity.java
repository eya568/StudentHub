package com.example.tp4;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class CalendarActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        SessionManager sessionManager = new SessionManager(this);
        int userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            userId = sessionManager.getUserId();
        }

        BottomNavHelper.setup(this, userId, R.id.nav_calendar);
    }
}
