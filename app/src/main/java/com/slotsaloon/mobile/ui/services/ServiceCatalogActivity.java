package com.slotsaloon.mobile.ui.services;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.Service;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.adapters.ServiceAdapter;
import java.util.List;

public class ServiceCatalogActivity extends AppCompatActivity {
    private RecyclerView mRvServices;
    private Button mBtnAddService;
    private ServiceAdapter mAdapter;
    private List<Service> mServices;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_catalog);

        mRvServices = findViewById(R.id.rvServiceCatalog);
        mBtnAddService = findViewById(R.id.btnAddService);

        mRvServices.setLayoutManager(new LinearLayoutManager(this));
        loadServiceData();

        mBtnAddService.setOnClickListener(v -> showAddServiceDialog());
    }

    private void loadServiceData() {
        mServices = SalonRepository.getInstance(this).getServices();
        mAdapter = new ServiceAdapter(mServices, service -> {
            Toast.makeText(this, service.name + " (" + service.durationMinutes + "m - LKR " + service.priceLkr + ")", Toast.LENGTH_SHORT).show();
        });
        mRvServices.setAdapter(mAdapter);
    }

    private void showAddServiceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Salon Treatment");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText inputName = new EditText(this);
        inputName.setHint("Treatment Name (e.g. Balayage & Glaze)");
        layout.addView(inputName);

        final EditText inputPrice = new EditText(this);
        inputPrice.setHint("Price in LKR (e.g. 5500)");
        inputPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(inputPrice);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            String priceStr = inputPrice.getText().toString().trim();
            if (!name.isEmpty() && !priceStr.isEmpty()) {
                double price = Double.parseDouble(priceStr);
                Service newSvc = new Service("svc_" + System.currentTimeMillis(), "br_colombo_01", "Styling",
                        name, "Custom client service offering.", 60, price, false);
                SalonRepository.getInstance(this).addService(newSvc);
                loadServiceData();
                Toast.makeText(this, "Added " + name + " to catalog", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
