package com.slotsaloon.mobile.ui.ai;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.ai.SalonAiAssistantEngine;

public class SalonAiConciergeActivity extends AppCompatActivity {
    private RecyclerView mRvChat;
    private EditText mEtQuery;
    private Button mBtnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salon_ai_concierge);

        mRvChat = findViewById(R.id.rvChatMessages);
        mEtQuery = findViewById(R.id.etAiQuery);
        mBtnSend = findViewById(R.id.btnSendAiQuery);

        mRvChat.setLayoutManager(new LinearLayoutManager(this));

        mBtnSend.setOnClickListener(v -> {
            String query = mEtQuery.getText().toString().trim();
            if (!query.isEmpty()) {
                mEtQuery.setText("");
                String reply = SalonAiAssistantEngine.getAssistantResponse(query);
            }
        });
    }
}
