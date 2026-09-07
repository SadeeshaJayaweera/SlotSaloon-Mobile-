package com.slotsaloon.mobile.ui.ai;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.ai.ChatMessage;
import com.slotsaloon.mobile.ai.SalonAiAssistantEngine;
import com.slotsaloon.mobile.ui.adapters.ChatBubbleAdapter;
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

        mAdapter = new ChatBubbleAdapter(mMessages);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        mRvChat.setLayoutManager(lm);
        mRvChat.setAdapter(mAdapter);

        // Initial assistant greeting
        addMessage(new ChatMessage("Hello! I am your SlotSaloon AI Concierge. How may I assist your booking today? You can ask about available slots, stylist recommendations, or patch test guidelines.", false));

        mBtnSend.setOnClickListener(v -> {
            String query = mEtQuery.getText().toString().trim();
            if (!query.isEmpty()) {
                mEtQuery.setText("");
                addMessage(new ChatMessage(query, true));

                // Process assistant response
                mRvChat.postDelayed(() -> {
                    String reply = SalonAiAssistantEngine.getAssistantResponse(query);
                    addMessage(new ChatMessage(reply, false));
                }, 400);
            }
        });
    }

    private void addMessage(ChatMessage msg) {
        mMessages.add(msg);
        mAdapter.notifyItemInserted(mMessages.size() - 1);
        mRvChat.scrollToPosition(mMessages.size() - 1);
    }
}
