package com.slotsaloon.mobile.ui.services;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Branch;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.security.audit.AuditLedger;
import com.slotsaloon.mobile.ui.adapters.ServiceAdapter;
import java.util.List;
import java.util.Locale;

public class ServiceCatalogActivity extends AppCompatActivity {
    private RecyclerView mRvServices;
    private Button mBtnAddService;
    private TextView mTvEmpty;
    private TextView mChipAll, mChipStyling, mChipColoring, mChipTreatments, mChipSpa;
    private ServiceAdapter mAdapter;
    private List<Service> mServices;
    private String mCategoryFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_catalog);

        mRvServices = findViewById(R.id.rvServiceCatalog);
        mBtnAddService = findViewById(R.id.btnAddService);
        mTvEmpty = findViewById(R.id.tvEmptyServices);
        Button btnBack = findViewById(R.id.btnServicesBack);
        btnBack.setOnClickListener(v -> finish());

        mChipAll = findViewById(R.id.chipSvcAll);
        mChipStyling = findViewById(R.id.chipSvcStyling);
        mChipColoring = findViewById(R.id.chipSvcColoring);
        mChipTreatments = findViewById(R.id.chipSvcTreatments);
        mChipSpa = findViewById(R.id.chipSvcSpa);

        mChipAll.setOnClickListener(v -> setCategoryFilter("ALL"));
        mChipStyling.setOnClickListener(v -> setCategoryFilter("Styling"));
        mChipColoring.setOnClickListener(v -> setCategoryFilter("Coloring"));
        mChipTreatments.setOnClickListener(v -> setCategoryFilter("Treatments"));
        mChipSpa.setOnClickListener(v -> setCategoryFilter("Spa"));

        mRvServices.setLayoutManager(new LinearLayoutManager(this));
        loadServiceData();

        mBtnAddService.setOnClickListener(v -> showServiceDialog(null));
    }

    private void setCategoryFilter(String category) {
        mCategoryFilter = category;
        styleChip(mChipAll, "ALL".equals(category));
        styleChip(mChipStyling, "Styling".equals(category));
        styleChip(mChipColoring, "Coloring".equals(category));
        styleChip(mChipTreatments, "Treatments".equals(category));
        styleChip(mChipSpa, "Spa".equals(category));
        applyFilter();
    }

    private void styleChip(TextView chip, boolean active) {
        chip.setBackgroundResource(active ? R.drawable.bg_chip_active : R.drawable.bg_chip_inactive);
        chip.setTextColor(Color.parseColor(active ? "#0B1120" : "#94A3B8"));
    }

    private void loadServiceData() {
        mServices = SalonRepository.getInstance(this).getServices();
        applyFilter();
    }

    private void applyFilter() {
        java.util.ArrayList<Service> filtered = new java.util.ArrayList<>();
        for (Service s : mServices) {
            if ("ALL".equals(mCategoryFilter) ||
                    (s.category != null && s.category.equalsIgnoreCase(mCategoryFilter))) {
                filtered.add(s);
            }
        }
        mTvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        mAdapter = new ServiceAdapter(filtered, this::showServiceDialog);
        mRvServices.setAdapter(mAdapter);
    }

    private void showServiceDialog(Service existing) {
        boolean isEdit = existing != null;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Edit Salon Treatment" : "Add New Salon Treatment");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        final EditText inputName = new EditText(this);
        inputName.setHint("Treatment Name (e.g. Balayage & Glaze)");
        layout.addView(inputName);

        final EditText inputCategory = new EditText(this);
        inputCategory.setHint("Category (Styling, Coloring, Spa, Treatments)");
        layout.addView(inputCategory);

        final EditText inputDesc = new EditText(this);
        inputDesc.setHint("Short Description");
        layout.addView(inputDesc);

        final EditText inputDuration = new EditText(this);
        inputDuration.setHint("Duration in minutes (e.g. 60)");
        inputDuration.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(inputDuration);

        final EditText inputPrice = new EditText(this);
        inputPrice.setHint("Price in LKR (e.g. 5500)");
        inputPrice.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(inputPrice);

        final CheckBox cbPatchTest = new CheckBox(this);
        cbPatchTest.setText("Requires 48h Allergy Patch Test");
        layout.addView(cbPatchTest);

        if (isEdit) {
            inputName.setText(existing.name);
            inputCategory.setText(existing.category);
            inputDesc.setText(existing.description);
            inputDuration.setText(String.valueOf(existing.durationMinutes));
            inputPrice.setText(String.format(Locale.US, "%.0f", existing.priceLkr));
            cbPatchTest.setChecked(existing.requiresPatchTest);
        }

        builder.setView(layout);

        builder.setPositiveButton(isEdit ? "Save Changes" : "Add Service", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            String priceStr = inputPrice.getText().toString().trim();
            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Treatment name and price are required", Toast.LENGTH_SHORT).show();
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Enter a valid numeric price", Toast.LENGTH_SHORT).show();
                return;
            }

            int duration = 60;
            String durStr = inputDuration.getText().toString().trim();
            if (!durStr.isEmpty()) {
                try {
                    duration = Math.max(15, Integer.parseInt(durStr));
                } catch (NumberFormatException ignored) {}
            }

            String category = inputCategory.getText().toString().trim();
            if (category.isEmpty()) category = "Styling";

            String desc = inputDesc.getText().toString().trim();
            if (desc.isEmpty()) desc = "Custom salon treatment offering.";

            boolean patchTest = cbPatchTest.isChecked();
            SalonRepository repo = SalonRepository.getInstance(this);

            if (isEdit) {
                existing.name = name;
                existing.category = category;
                existing.description = desc;
                existing.durationMinutes = duration;
                existing.priceLkr = price;
                existing.requiresPatchTest = patchTest;
                repo.updateService(existing);
                try {
                    AuditLedger.getInstance(this).recordEvent("SERVICE_UPDATED", "OWNER", existing.id,
                            "Updated service: " + name);
                } catch (Exception ignored) {}
                Toast.makeText(this, "Updated " + name, Toast.LENGTH_SHORT).show();
            } else {
                Branch br = repo.getPrimaryBranch();
                Service newSvc = new Service(
                        "svc_" + System.currentTimeMillis(),
                        br != null ? br.id : "br_colombo_01",
                        category, name, desc, duration, price, patchTest
                );
                repo.addService(newSvc);
                try {
                    AuditLedger.getInstance(this).recordEvent("SERVICE_ADDED", "OWNER", newSvc.id,
                            "Added service: " + name + " (LKR " + price + ")");
                } catch (Exception ignored) {}
                Toast.makeText(this, "Added " + name + " to catalog", Toast.LENGTH_SHORT).show();
            }
            loadServiceData();
        });

        if (isEdit) {
            builder.setNeutralButton("Delete", (dialog, which) -> {
                SalonRepository.getInstance(this).deleteService(existing.id);
                try {
                    AuditLedger.getInstance(this).recordEvent("SERVICE_DELETED", "OWNER", existing.id,
                            "Deleted service: " + existing.name);
                } catch (Exception ignored) {}
                loadServiceData();
                Toast.makeText(this, "Deleted " + existing.name, Toast.LENGTH_SHORT).show();
            });
        }

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
