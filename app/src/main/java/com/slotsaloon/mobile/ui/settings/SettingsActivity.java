package com.slotsaloon.mobile.ui.settings;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Salon;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.security.audit.AuditLogEntry;
import com.slotsaloon.mobile.security.auth.AuthTokenManager;
import com.slotsaloon.mobile.security.auth.SessionContext;
import com.slotsaloon.mobile.ui.auth.LoginActivity;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Switch switchBiometrics = findViewById(R.id.switchBiometrics);
        Button btnAuditLog = findViewById(R.id.btnViewAuditLog);
        Button btnResetDemo = findViewById(R.id.btnResetDemoData);
        Button btnLogout = findViewById(R.id.btnLogout);
        TextView tvSalonName = findViewById(R.id.tvSettingsSalonName);
        TextView tvSalonDetails = findViewById(R.id.tvSettingsSalonDetails);

        SalonRepository repo = SalonRepository.getInstance(this);
        Salon salon = repo.getSalon();
        Branch branch = repo.getPrimaryBranch();

        if (salon != null) {
            tvSalonName.setText(salon.name + (branch != null ? " — " + branch.name : ""));
            String email = SessionContext.getInstance().getUserEmail() != null
                    ? SessionContext.getInstance().getUserEmail() : salon.ownerEmail;
            tvSalonDetails.setText(
                    "Account: " + email + "\n" +
                    "Branches: " + repo.getBranches().size() +
                    " • Stylists: " + repo.getStaffList().size() +
                    " • Services: " + repo.getServices().size() + "\n" +
                    "Timezone: " + (branch != null ? branch.timezone : "Asia/Colombo") + "\n" +
                    "Currency: Sri Lankan Rupee (LKR)\n" +
                    "Platform Fee: " + (salon.isFoundingSalon ? "0% (Founding Partner)" : "Standard")
            );
        }

        switchBiometrics.setChecked(repo.isBiometricEnabled());
        switchBiometrics.setOnCheckedChangeListener((buttonView, isChecked) -> {
            repo.setBiometricEnabled(isChecked);
            try {
                AuditLedger.getInstance(this).recordEvent(
                        "BIOMETRIC_PREF_CHANGED",
                        "OWNER",
                        "SETTINGS",
                        "Biometric unlock set to " + isChecked
                );
            } catch (Exception ignored) {}
            Toast.makeText(this, isChecked ? "Biometric unlock enabled" : "Biometric unlock disabled", Toast.LENGTH_SHORT).show();
        });

        btnAuditLog.setOnClickListener(v -> showAuditLedgerDialog());

        btnResetDemo.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Restore Demo Data?")
                .setMessage("This will reset branches, staff, services, bookings, and ledger back to The Crown Saloon defaults.")
                .setPositiveButton("Restore", (d, w) -> {
                    repo.resetToDemoData();
                    Toast.makeText(this, "Demo workspace restored", Toast.LENGTH_SHORT).show();
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show());

        btnLogout.setOnClickListener(v -> {
            new AuthTokenManager(this).clearTokens();
            SessionContext.getInstance().logout();
            Toast.makeText(this, "Signed out of salon workspace", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void showAuditLedgerDialog() {
        List<AuditLogEntry> entries = AuditLedger.getInstance(this).getEntries();
        StringBuilder sb = new StringBuilder();
        sb.append("Total Verified Merkle Blocks: ").append(entries.size()).append("\n\n");

        for (int i = Math.max(0, entries.size() - 6); i < entries.size(); i++) {
            AuditLogEntry e = entries.get(i);
            String shortHash = e.currentHash != null && e.currentHash.length() >= 16
                    ? e.currentHash.substring(0, 16) : String.valueOf(e.currentHash);
            sb.append("#").append(e.index).append(" [").append(e.action).append("]\n")
              .append("Actor: ").append(e.actorId).append("\n")
              .append("Hash: ").append(shortHash).append("...\n\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Merkle-Chained Audit Ledger")
                .setMessage(sb.toString())
                .setPositiveButton("Verify Integrity", (dialog, which) -> {
                    boolean valid = AuditLedger.getInstance(this).verifyLedgerIntegrity();
                    Toast.makeText(this, valid ? "✓ Merkle Chain Valid & Tamper-Free" : "⚠️ Chain Invalid", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
