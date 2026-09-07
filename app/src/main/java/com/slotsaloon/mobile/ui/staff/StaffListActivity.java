package com.slotsaloon.mobile.ui.staff;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Staff;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.adapters.StaffAdapter;
import java.util.List;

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

        mBtnAddStaff.setOnClickListener(v -> showAddStaffDialog());
    }

    private void loadStaffData() {
        mStaffList = SalonRepository.getInstance(this).getStaffList();
        mAdapter = new StaffAdapter(mStaffList, staff -> {
            Toast.makeText(this, "Stylist: " + staff.name + " (" + staff.roleTitle + ")", Toast.LENGTH_SHORT).show();
        });
        mRvStaff.setAdapter(mAdapter);
    }

    private void showAddStaffDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Salon Stylist");

        View view = LayoutInflater.from(this).inflate(R.layout.item_staff, null);
        final EditText inputName = new EditText(this);
        inputName.setHint("Stylist Full Name");
        builder.setView(inputName);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            if (!name.isEmpty()) {
                Staff newStaff = new Staff("st_" + System.currentTimeMillis(), "br_colombo_01", name,
                        name.toLowerCase().replace(" ", ".") + "@thecrownsaloon.lk", "+94 77 000 0000", "Stylist", 5.0);
                newStaff.commissionRate = 0.40;
                SalonRepository.getInstance(this).addStaff(newStaff);
                loadStaffData();
                Toast.makeText(this, "Added " + name + " to salon staff", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
