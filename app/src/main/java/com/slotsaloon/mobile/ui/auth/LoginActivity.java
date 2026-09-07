package com.slotsaloon.mobile.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.security.auth.AuthTokenManager;
import com.slotsaloon.mobile.security.auth.SessionContext;
import com.slotsaloon.mobile.security.biometric.BiometricAuthCallback;
import com.slotsaloon.mobile.security.biometric.BiometricAuthManager;
import com.slotsaloon.mobile.ui.dashboard.DashboardActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText mEtEmail;
    private EditText mEtPassword;
    private Button mBtnLogin;
    private Button mBtnBiometric;
    private TextView mTvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mEtEmail = findViewById(R.id.etEmail);
        mEtPassword = findViewById(R.id.etPassword);
        mBtnLogin = findViewById(R.id.btnLogin);
        mBtnBiometric = findViewById(R.id.btnBiometricLogin);
        mTvRegister = findViewById(R.id.tvRegisterPrompt);

        mBtnLogin.setOnClickListener(v -> performLogin());

        mTvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        mBtnBiometric.setOnClickListener(v -> {
            if (BiometricAuthManager.isBiometricAvailable(this)) {
                BiometricAuthManager.authenticate(this, "SlotSaloon Biometrics", "Verify to unlock your salon workspace", new BiometricAuthCallback() {
                    @Override
                    public void onAuthSuccess() {
                        proceedToDashboard("owner@thecrownsaloon.lk", "Salon Owner");
                    }

                    @Override
                    public void onAuthFailed(String errorMessage) {
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onAuthError(int errorCode, CharSequence errString) {
                        Toast.makeText(LoginActivity.this, errString, Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Biometrics unavailable on this device", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performLogin() {
        String email = mEtEmail.getText().toString().trim();
        String password = mEtPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        proceedToDashboard(email, "Salon Owner");
    }

    private void proceedToDashboard(String email, String name) {
        AuthTokenManager tm = new AuthTokenManager(this);
        tm.saveTokens("jwt_access_" + System.currentTimeMillis(), "jwt_refresh_" + System.currentTimeMillis(), 86400);

        SessionContext.getInstance().setSession("usr_001", email, name, "sal_crown_01", "the-crown-saloon", "OWNER");

        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
