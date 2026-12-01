package com.example.luxevista;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashScreenActivity extends AppCompatActivity {
    private static final int SPLASH_DURATION = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing()) return;
            // Returning user: go straight to their home screen. Otherwise show the intro.
            RoleRouter.openHome(SplashScreenActivity.this, this::openIntro);
        }, SPLASH_DURATION);
    }

    private void openIntro() {
        if (isFinishing()) return;
        startActivity(new Intent(SplashScreenActivity.this, EnjoyTripActivity.class));
        finish();
    }
} 