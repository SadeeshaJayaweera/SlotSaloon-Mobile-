package com.slotsaloon.mobile.ui.ai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.ai.ChatMessage;
import com.slotsaloon.mobile.ai.SalonAiAssistantEngine;
import com.slotsaloon.mobile.data.repository.SalonRepository;
import com.slotsaloon.mobile.ui.adapters.ChatBubbleAdapter;
import com.slotsaloon.mobile.ui.wizard.SmartBookingWizardActivity;
import java.util.ArrayList;
import java.util.List;

public class SalonAiConciergeActivity extends AppCompatActivity {
    private RecyclerView mRvChat;
    private EditText mEtQuery;
    private Button mBtnSend;
    private ChatBubbleAdapter mAdapter;
    private final List<ChatMessage> mMessages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salon_ai_concierge);

        mRvChat = findViewById(R.id.rvChatMessages);
        mEtQuery = findViewById(R.id.etAiQuery);
        mBtnSend = findViewById(R.id.btnSendAiQuery);
        Button btnBookNow = findViewById(R.id.btnAiOpenWizard);
        Button btnBack = findViewById(R.id.btnAiBack);
        btnBack.setOnClickListener(v -> finish());

        TextView chipPricing = findViewById(R.id.chipPromptPricing);
        TextView chipStylists = findViewById(R.id.chipPromptStylists);
        TextView chipSummary = findViewById(R.id.chipPromptSummary);
        TextView chipPatch = findViewById(R.id.chipPromptPatchTest);

        mAdapter = new ChatBubbleAdapter(mMessages);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        mRvChat.setLayoutManager(lm);
        mRvChat.setAdapter(mAdapter);

        SalonRepository repo = SalonRepository.getInstance(this);
        addMessage(new ChatMessage(
                "Hello! I am your SlotSaloon AI Concierge for " + repo.getSalon().name +
                ". Ask about live pricing, stylists, today's revenue summary, or 48h patch test guidelines!",
                false
        ));

        btnBookNow.setOnClickListener(v ->
                startActivity(new Intent(this, SmartBookingWizardActivity.class)));

        mBtnSend.setOnClickListener(v -> sendPrompt(mEtQuery.getText().toString().trim()));

        chipPricing.setOnClickListener(v -> sendPrompt("Show me service pricing"));
        chipStylists.setOnClickListener(v -> sendPrompt("Who are our stylists?"));
        chipSummary.setOnClickListener(v -> sendPrompt("Give me today's summary"));
        chipPatch.setOnClickListener(v -> sendPrompt("Explain patch test rules"));
    }

    private void sendPrompt(String query) {
        if (query.isEmpty()) return;
        mEtQuery.setText("");
        addMessage(new ChatMessage(query, true));

        mRvChat.postDelayed(() -> {
            String reply = SalonAiAssistantEngine.getAssistantResponse(
                    query, SalonRepository.getInstance(this)
            );
            addMessage(new ChatMessage(reply, false));
        }, 250);
    }

    private void addMessage(ChatMessage msg) {
        mMessages.add(msg);
        mAdapter.notifyItemInserted(mMessages.size() - 1);
        mRvChat.scrollToPosition(mMessages.size() - 1);
    }
}
