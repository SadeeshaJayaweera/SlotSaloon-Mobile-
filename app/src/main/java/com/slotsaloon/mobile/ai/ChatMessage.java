package com.slotsaloon.mobile.ai;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    public final String text;
    public final boolean isUser;
    public final long timestamp;

    public ChatMessage(String text, boolean isUser) {
        this.text = text;
        this.isUser = isUser;
        this.timestamp = System.currentTimeMillis();
    }
}
