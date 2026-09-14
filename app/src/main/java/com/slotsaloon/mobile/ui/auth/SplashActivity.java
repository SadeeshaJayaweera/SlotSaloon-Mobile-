package com.slotsaloon.mobile.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.security.auth.AuthTokenManager;
import com.slotsaloon.mobile.ui.dashboard.DashboardActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            AuthTokenManager tokenManager = new AuthTokenManager(this);
            if (tokenManager.getAccessToken() != null && !tokenManager.isAccessTokenExpired()) {
                startActivity(new Intent(SplashActivity.this, DashboardActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        }, 1200);
    }
}
