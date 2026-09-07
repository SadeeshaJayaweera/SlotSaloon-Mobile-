package com.slotsaloon.mobile.ui.billing;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.BillingLedgerEntry;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.adapters.LedgerAdapter;
import java.util.List;

public class BillingLedgerActivity extends AppCompatActivity {
    private RecyclerView mRvLedger;
    private LedgerAdapter mAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_billing_ledger);

        mRvLedger = findViewById(R.id.rvLedgerTransactions);
        mRvLedger.setLayoutManager(new LinearLayoutManager(this));

        List<BillingLedgerEntry> entries = SalonRepository.getInstance(this).getLedgerEntries();
        mAdapter = new LedgerAdapter(entries);
        mRvLedger.setAdapter(mAdapter);
    }
}
