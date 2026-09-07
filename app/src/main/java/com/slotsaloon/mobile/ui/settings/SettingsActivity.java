package com.slotsaloon.mobile.ui.settings;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.security.audit.AuditLogEntry;
import com.slotsaloon.mobile.security.auth.AuthTokenManager;
import com.slotsaloon.mobile.security.auth.SessionContext;
import com.slotsaloon.mobile.ui.auth.LoginActivity;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    private Switch mSwitchBiometrics;
    private Button mBtnAuditLog;
    private Button mBtnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        mSwitchBiometrics = findViewById(R.id.switchBiometrics);
        mBtnAuditLog = findViewById(R.id.btnViewAuditLog);
        mBtnLogout = findViewById(R.id.btnLogout);

        mBtnAuditLog.setOnClickListener(v -> showAuditLedgerDialog());

        mBtnLogout.setOnClickListener(v -> {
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

        for (int i = Math.max(0, entries.size() - 5); i < entries.size(); i++) {
            AuditLogEntry e = entries.get(i);
            sb.append("#").append(e.index).append(" [").append(e.action).append("]\n")
              .append("Actor: ").append(e.actorId).append("\n")
              .append("Hash: ").append(e.currentHash.substring(0, 16)).append("...\n\n");
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Merkle-Chained Audit Ledger");
        builder.setMessage(sb.toString());
        builder.setPositiveButton("Verify Integrity", (dialog, which) -> {
            boolean valid = AuditLedger.getInstance(this).verifyLedgerIntegrity();
            Toast.makeText(this, valid ? "✓ Merkle Chain Valid & Tamper-Free" : "⚠️ Chain Invalid", Toast.LENGTH_LONG).show();
        });
        builder.setNegativeButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
