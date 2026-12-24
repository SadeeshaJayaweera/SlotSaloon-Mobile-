package com.slotsaloon.mobile.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.security.audit.AuditLedger;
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
    private Button mBtnDemoLogin;
    private TextView mTvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mEtEmail = findViewById(R.id.etEmail);
        mEtPassword = findViewById(R.id.etPassword);
        mBtnLogin = findViewById(R.id.btnLogin);
        mBtnBiometric = findViewById(R.id.btnBiometricLogin);
        mBtnDemoLogin = findViewById(R.id.btnDemoLogin);
        mTvRegister = findViewById(R.id.tvRegisterPrompt);

        Salon salon = SalonRepository.getInstance(this).getSalon();
        if (salon != null && salon.ownerEmail != null) {
            mEtEmail.setText(salon.ownerEmail);
        }

        mBtnLogin.setOnClickListener(v -> performLogin());

        mBtnDemoLogin.setOnClickListener(v -> {
            Salon demoSalon = SalonRepository.getInstance(this).getSalon();
            String email = demoSalon != null && demoSalon.ownerEmail != null
                    ? demoSalon.ownerEmail : "owner@thecrownsaloon.lk";
            proceedToDashboard(email, "Salon Owner", "DEMO_LOGIN");
        });

        mTvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        mBtnBiometric.setOnClickListener(v -> {
            if (!SalonRepository.getInstance(this).isBiometricEnabled()) {
                Toast.makeText(this, "Biometric unlock is disabled in Settings.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (BiometricAuthManager.isBiometricAvailable(this)) {
                BiometricAuthManager.authenticate(
                        this,
                        "SlotSaloon Biometrics",
                        "Verify to unlock your salon workspace",
                        new BiometricAuthCallback() {
                            @Override
                            public void onAuthSuccess() {
                                Salon current = SalonRepository.getInstance(LoginActivity.this).getSalon();
                                String email = current != null && current.ownerEmail != null
                                        ? current.ownerEmail : "owner@thecrownsaloon.lk";
                                proceedToDashboard(email, "Salon Owner", "BIOMETRIC_LOGIN");
                            }

                            @Override
                            public void onAuthFailed(String errorMessage) {
                                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onAuthError(int errorCode, CharSequence errString) {
                                Toast.makeText(LoginActivity.this, errString, Toast.LENGTH_SHORT).show();
                            }
                        }
                );
            } else {
                Toast.makeText(this, "Biometrics unavailable on this device. Use password or Demo login.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performLogin() {
        String email = mEtEmail.getText().toString().trim();
        String password = mEtPassword.getText().toString().trim();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mEtEmail.setError("Enter a valid email address");
            mEtEmail.requestFocus();
            return;
        }
        if (password.length() < 4) {
            mEtPassword.setError("Password must be at least 4 characters");
            mEtPassword.requestFocus();
            return;
        }

        proceedToDashboard(email, "Salon Owner", "PASSWORD_LOGIN");
    }

    private void proceedToDashboard(String email, String name, String method) {
        Salon salon = SalonRepository.getInstance(this).getSalon();
        String salonId = salon != null ? salon.id : "sal_crown_01";
        String salonSlug = salon != null ? salon.slug : "the-crown-saloon";

        AuthTokenManager tm = new AuthTokenManager(this);
        tm.saveTokens(
                "jwt_access_" + System.currentTimeMillis(),
                "jwt_refresh_" + System.currentTimeMillis(),
                86400
        );

        SessionContext.getInstance().setSession("usr_001", email, name, salonId, salonSlug, "OWNER");

        try {
            AuditLedger.getInstance(this).recordEvent(
                    method,
                    email,
                    salonId,
                    "Signed into workspace: " + (salon != null ? salon.name : salonId)
            );
        } catch (Exception ignored) {}

        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
