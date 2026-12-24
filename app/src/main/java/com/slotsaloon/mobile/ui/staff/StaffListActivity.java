package com.slotsaloon.mobile.ui.staff;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Staff;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.ui.adapters.StaffAdapter;
import java.util.List;
import java.util.Locale;

public class StaffListActivity extends AppCompatActivity {
    private RecyclerView mRvStaff;
    private Button mBtnAddStaff;
    private StaffAdapter mAdapter;
    private List<Staff> mStaffList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_list);

        mRvStaff = findViewById(R.id.rvStaffList);
        mBtnAddStaff = findViewById(R.id.btnAddStylist);

        mRvStaff.setLayoutManager(new LinearLayoutManager(this));
        loadStaffData();

        mBtnAddStaff.setOnClickListener(v -> showStaffDialog(null));
    }

    private void loadStaffData() {
        mStaffList = SalonRepository.getInstance(this).getStaffList();
        mAdapter = new StaffAdapter(mStaffList, this::showStaffDialog);
        mRvStaff.setAdapter(mAdapter);
    }

    private void showStaffDialog(Staff existing) {
        boolean isEdit = existing != null;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Edit Stylist Profile" : "Add New Salon Stylist");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        final EditText inputName = new EditText(this);
        inputName.setHint("Full Name");
        layout.addView(inputName);

        final EditText inputRole = new EditText(this);
        inputRole.setHint("Role Title (e.g. Senior Colorist)");
        layout.addView(inputRole);

        final EditText inputEmail = new EditText(this);
        inputEmail.setHint("Email Address");
        inputEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        layout.addView(inputEmail);

        final EditText inputPhone = new EditText(this);
        inputPhone.setHint("Phone (+94 77 ...)");
        inputPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        layout.addView(inputPhone);

        final EditText inputComm = new EditText(this);
        inputComm.setHint("Commission % (e.g. 40)");
        inputComm.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(inputComm);

        if (isEdit) {
            inputName.setText(existing.name);
            inputRole.setText(existing.roleTitle);
            inputEmail.setText(existing.email);
            inputPhone.setText(existing.phone);
            inputComm.setText(String.format(Locale.US, "%.0f", existing.commissionRate * 100));
        }

        builder.setView(layout);

        builder.setPositiveButton(isEdit ? "Save Changes" : "Add Stylist", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Stylist name is required", Toast.LENGTH_SHORT).show();
                return;
            }
            String role = inputRole.getText().toString().trim();
            if (role.isEmpty()) role = "Stylist";

            String email = inputEmail.getText().toString().trim();
            if (email.isEmpty()) {
                email = name.toLowerCase(Locale.US).replaceAll("[^a-z0-9]", ".") + "@thecrownsaloon.lk";
            }
            String phone = inputPhone.getText().toString().trim();
            if (phone.isEmpty()) phone = "+94 77 000 0000";

            double commRate = 0.40;
            String commStr = inputComm.getText().toString().trim();
            if (!commStr.isEmpty()) {
                try {
                    double pct = Double.parseDouble(commStr);
                    commRate = Math.max(0.0, Math.min(1.0, pct / 100.0));
                } catch (NumberFormatException ignored) {}
            }

            SalonRepository repo = SalonRepository.getInstance(this);
            if (isEdit) {
                existing.name = name;
                existing.roleTitle = role;
                existing.email = email;
                existing.phone = phone;
                existing.commissionRate = commRate;
                repo.updateStaff(existing);
                try {
                    AuditLedger.getInstance(this).recordEvent("STAFF_UPDATED", "OWNER", existing.id,
                            "Updated stylist profile: " + name);
                } catch (Exception ignored) {}
                Toast.makeText(this, "Updated " + name, Toast.LENGTH_SHORT).show();
            } else {
                Branch br = repo.getPrimaryBranch();
                Staff newStaff = new Staff(
                        "st_" + System.currentTimeMillis(),
                        br != null ? br.id : "br_colombo_01",
                        name, email, phone, role, 5.0
                );
                newStaff.commissionRate = commRate;
                repo.addStaff(newStaff);
                try {
                    AuditLedger.getInstance(this).recordEvent("STAFF_ADDED", "OWNER", newStaff.id,
                            "Added stylist: " + name + " (" + role + ")");
                } catch (Exception ignored) {}
                Toast.makeText(this, "Added " + name + " to salon staff", Toast.LENGTH_SHORT).show();
            }
            loadStaffData();
        });

        if (isEdit) {
            builder.setNeutralButton("Remove", (dialog, which) -> {
                SalonRepository.getInstance(this).deleteStaff(existing.id);
                try {
                    AuditLedger.getInstance(this).recordEvent("STAFF_REMOVED", "OWNER", existing.id,
                            "Removed stylist: " + existing.name);
                } catch (Exception ignored) {}
                loadStaffData();
                Toast.makeText(this, "Removed " + existing.name, Toast.LENGTH_SHORT).show();
            });
        }

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
