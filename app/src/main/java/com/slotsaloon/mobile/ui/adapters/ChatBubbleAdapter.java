package com.slotsaloon.mobile.ui.adapters;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.slotsaloon.mobile.R;
import com.slotsaloon.mobile.ai.ChatMessage;
import java.util.List;

public class ChatBubbleAdapter extends RecyclerView.Adapter<ChatBubbleAdapter.ChatViewHolder> {
    private final List<ChatMessage> mMessages;

    public ChatBubbleAdapter(List<ChatMessage> messages) {
        mMessages = messages;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_bubble, parent, false);
        return new ChatViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage msg = mMessages.get(position);
        holder.tvMessage.setText(msg.text);

        LinearLayout layout = (LinearLayout) holder.itemView;
        if (msg.isUser) {
            layout.setGravity(Gravity.END);
            holder.tvSender.setText("You");
            holder.tvSender.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.primary_amber_light));
            holder.tvMessage.setBackgroundResource(R.drawable.btn_primary_amber);
            holder.tvMessage.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.bg_obsidian));
        } else {
            layout.setGravity(Gravity.START);
            holder.tvSender.setText("SlotSaloon Concierge 🤖");
            holder.tvSender.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.accent_gold));
            holder.tvMessage.setBackgroundResource(R.drawable.bg_card_obsidian);
            holder.tvMessage.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.text_primary));
        }
    }

    @Override
    public int getItemCount() {
        return mMessages.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSender;
        TextView tvMessage;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSender = itemView.findViewById(R.id.tvChatSender);
            tvMessage = itemView.findViewById(R.id.tvChatMessage);
        }
    }
}
