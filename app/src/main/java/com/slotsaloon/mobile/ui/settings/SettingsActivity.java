package com.slotsaloon.mobile.ui.settings;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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
    private TextView mTvSalonName;
    private TextView mTvSalonDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Button btnBack = findViewById(R.id.btnSettingsBack);
        btnBack.setOnClickListener(v -> finish());

        Switch switchBiometrics = findViewById(R.id.switchBiometrics);
        Button btnAuditLog = findViewById(R.id.btnViewAuditLog);
        Button btnEditProfile = findViewById(R.id.btnEditSalonProfile);
        Button btnBranches = findViewById(R.id.btnManageBranches);
        Button btnResetDemo = findViewById(R.id.btnResetDemoData);
        Button btnLogout = findViewById(R.id.btnLogout);
        mTvSalonName = findViewById(R.id.tvSettingsSalonName);
        mTvSalonDetails = findViewById(R.id.tvSettingsSalonDetails);

        SalonRepository repo = SalonRepository.getInstance(this);
        refreshSalonInfo();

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
        btnEditProfile.setOnClickListener(v -> showEditSalonDialog());
        btnBranches.setOnClickListener(v -> showBranchesDialog());

        btnResetDemo.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Restore Demo Data?")
                .setMessage("This will reset branches, staff, services, bookings, and ledger back to The Crown Saloon defaults.")
                .setPositiveButton("Restore", (d, w) -> {
                    repo.resetToDemoData();
                    Toast.makeText(this, "Demo workspace restored", Toast.LENGTH_SHORT).show();
                    refreshSalonInfo();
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

    private void refreshSalonInfo() {
        SalonRepository repo = SalonRepository.getInstance(this);
        Salon salon = repo.getSalon();
        Branch branch = repo.getPrimaryBranch();

        if (salon != null) {
            mTvSalonName.setText(salon.name + (branch != null ? " — " + branch.name : ""));
            String email = SessionContext.getInstance().getUserEmail() != null
                    ? SessionContext.getInstance().getUserEmail() : salon.ownerEmail;
            mTvSalonDetails.setText(
                    "Owner Email: " + email + "\n" +
                    "Phone: " + (salon.phone != null ? salon.phone : "N/A") + "\n" +
                    "Branches: " + repo.getBranches().size() +
                    " • Stylists: " + repo.getStaffList().size() +
                    " • Services: " + repo.getServices().size() + "\n" +
                    "Timezone: " + (branch != null ? branch.timezone : "Asia/Colombo") + "\n" +
                    "Currency: Sri Lankan Rupee (LKR)\n" +
                    "Platform Fee: " + (salon.isFoundingSalon ? "0% (Founding Partner)" : "Standard")
            );
        }
    }

    private void showEditSalonDialog() {
        SalonRepository repo = SalonRepository.getInstance(this);
        Salon salon = repo.getSalon();
        if (salon == null) return;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        final EditText etName = new EditText(this);
        etName.setHint("Salon Name");
        etName.setText(salon.name);
        layout.addView(etName);

        final EditText etEmail = new EditText(this);
        etEmail.setHint("Owner Email");
        etEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etEmail.setText(salon.ownerEmail);
        layout.addView(etEmail);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Phone Number");
        etPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        etPhone.setText(salon.phone);
        layout.addView(etPhone);

        new AlertDialog.Builder(this)
                .setTitle("Edit Salon Profile")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Salon name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    salon.name = name;
                    salon.ownerEmail = etEmail.getText().toString().trim();
                    salon.phone = etPhone.getText().toString().trim();
                    repo.updateSalon(salon);
                    try {
                        AuditLedger.getInstance(this).recordEvent("SALON_PROFILE_UPDATED",
                                salon.ownerEmail, salon.id, "Updated salon name to " + name);
                    } catch (Exception ignored) {}
                    refreshSalonInfo();
                    Toast.makeText(this, "Salon profile updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBranchesDialog() {
        SalonRepository repo = SalonRepository.getInstance(this);
        List<Branch> branches = repo.getBranches();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < branches.size(); i++) {
            Branch b = branches.get(i);
            sb.append(i + 1).append(". ").append(b.name).append("\n")
              .append("   ").append(b.address).append("\n")
              .append("   ").append(b.phone).append(" • ").append(b.timezone).append("\n\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Salon Branches (" + branches.size() + ")")
                .setMessage(sb.toString().trim())
                .setPositiveButton("+ Add Branch", (d, w) -> showAddBranchDialog())
                .setNegativeButton("Close", null)
                .show();
    }

    private void showAddBranchDialog() {
        SalonRepository repo = SalonRepository.getInstance(this);
        Salon salon = repo.getSalon();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        final EditText etName = new EditText(this);
        etName.setHint("Branch Name (e.g. Galle Fort Branch)");
        layout.addView(etName);

        final EditText etAddress = new EditText(this);
        etAddress.setHint("Street Address");
        layout.addView(etAddress);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Branch Phone (+94 ...)");
        etPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        layout.addView(etPhone);

        new AlertDialog.Builder(this)
                .setTitle("Add New Branch")
                .setView(layout)
                .setPositiveButton("Add Branch", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Branch name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String addr = etAddress.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    Branch branch = new Branch(
                            "br_" + System.currentTimeMillis(),
                            salon != null ? salon.id : "sal_crown_01",
                            name,
                            addr.isEmpty() ? "Sri Lanka" : addr,
                            phone.isEmpty() ? "+94 11 000 0000" : phone,
                            "Asia/Colombo",
                            30
                    );
                    repo.addBranch(branch);
                    try {
                        AuditLedger.getInstance(this).recordEvent("BRANCH_ADDED", "OWNER",
                                branch.id, "Added branch: " + name);
                    } catch (Exception ignored) {}
                    refreshSalonInfo();
                    Toast.makeText(this, "Added branch: " + name, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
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
