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
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.security.auth.AuthTokenManager;
import com.slotsaloon.mobile.security.auth.SessionContext;
import com.slotsaloon.mobile.ui.dashboard.DashboardActivity;

public class RegisterActivity extends AppCompatActivity {
    private EditText mEtSalonName;
    private EditText mEtBranchAddress;
    private EditText mEtOwnerName;
    private EditText mEtEmail;
    private EditText mEtPassword;
    private Button mBtnRegister;
    private TextView mTvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mEtSalonName = findViewById(R.id.etRegSalonName);
        mEtBranchAddress = findViewById(R.id.etRegBranchAddress);
        mEtOwnerName = findViewById(R.id.etRegOwnerName);
        mEtEmail = findViewById(R.id.etRegEmail);
        mEtPassword = findViewById(R.id.etRegPassword);
        mBtnRegister = findViewById(R.id.btnSubmitRegister);
        mTvBackToLogin = findViewById(R.id.tvBackToLogin);

        mBtnRegister.setOnClickListener(v -> performRegistration());
        mTvBackToLogin.setOnClickListener(v -> finish());
    }

    private void performRegistration() {
        String salonName = mEtSalonName.getText().toString().trim();
        String branchAddr = mEtBranchAddress.getText().toString().trim();
        String ownerName = mEtOwnerName.getText().toString().trim();
        String email = mEtEmail.getText().toString().trim();
        String password = mEtPassword.getText().toString().trim();

        if (salonName.isEmpty()) {
            mEtSalonName.setError("Salon name is required");
            mEtSalonName.requestFocus();
            return;
        }
        if (ownerName.isEmpty()) {
            mEtOwnerName.setError("Owner name is required");
            mEtOwnerName.requestFocus();
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mEtEmail.setError("Enter a valid email address");
            mEtEmail.requestFocus();
            return;
        }
        if (password.length() < 6) {
            mEtPassword.setError("Password must be at least 6 characters");
            mEtPassword.requestFocus();
            return;
        }

        String salonId = "sal_" + System.currentTimeMillis();
        String salonSlug = salonName.toLowerCase().replaceAll("[^a-z0-9]+", "-");

        Salon newSalon = new Salon(salonId, salonName, salonSlug, email, "+94 11 000 0000", "#D97706", true);
        Branch newBranch = new Branch(
                "br_" + System.currentTimeMillis(),
                salonId,
                salonName + " - Main Branch",
                branchAddr.isEmpty() ? "Colombo, Sri Lanka" : branchAddr,
                "+94 11 000 0000",
                "Asia/Colombo",
                30
        );

        SalonRepository repo = SalonRepository.getInstance(this);
        repo.updateSalon(newSalon);
        repo.addBranch(newBranch);

        AuthTokenManager tm = new AuthTokenManager(this);
        tm.saveTokens(
                "token_reg_" + System.currentTimeMillis(),
                "refresh_" + System.currentTimeMillis(),
                86400
        );

        SessionContext.getInstance().setSession(
                "usr_" + System.currentTimeMillis(),
                email,
                ownerName,
                salonId,
                salonSlug,
                "OWNER"
        );

        try {
            AuditLedger.getInstance(this).recordEvent(
                    "SALON_WORKSPACE_CREATED",
                    email,
                    salonId,
                    "Registered new enterprise salon workspace: " + salonName
            );
        } catch (Exception ignored) {}

        Toast.makeText(this, "Welcome to SlotSaloon, " + ownerName + "!", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
