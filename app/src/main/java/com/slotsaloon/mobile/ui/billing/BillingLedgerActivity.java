package com.slotsaloon.mobile.ui.billing;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.data.model.BillingLedgerEntry;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.adapters.LedgerAdapter;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;
import java.util.List;

public class BillingLedgerActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_billing_ledger);

        TextView tvCount = findViewById(R.id.tvLedgerCountBadge);
        TextView tvGross = findViewById(R.id.tvLedgerGrossRevenue);
        TextView tvWaived = findViewById(R.id.tvLedgerWaivedFees);
        RecyclerView rvLedger = findViewById(R.id.rvLedgerTransactions);
        Button btnBack = findViewById(R.id.btnLedgerBack);
        btnBack.setOnClickListener(v -> finish());

        SalonRepository repo = SalonRepository.getInstance(this);
        List<BillingLedgerEntry> entries = repo.getLedgerEntries();

        tvCount.setText(entries.size() + " entries");
        tvGross.setText(CurrencyFormatter.formatLkr(repo.getTodayRevenue()));
        tvWaived.setText(CurrencyFormatter.formatLkr(repo.getTotalWaivedFeesLkr()));

        rvLedger.setLayoutManager(new LinearLayoutManager(this));
        rvLedger.setAdapter(new LedgerAdapter(entries));
    }
}
