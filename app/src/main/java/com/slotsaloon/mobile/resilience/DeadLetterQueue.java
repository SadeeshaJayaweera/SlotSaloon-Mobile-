package com.slotsaloon.mobile.resilience;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DeadLetterQueue {
    public static class PoisonMessage implements Serializable {
        public final String id;
        public final String payload;
        public final String lastError;
        public final int attempts;
        public final long failedAt;

        public PoisonMessage(String id, String payload, String lastError, int attempts) {
            this.id = id;
            this.payload = payload;
            this.lastError = lastError;
            this.attempts = attempts;
            this.failedAt = System.currentTimeMillis();
        }
    }

    private final List<PoisonMessage> mQueue = new ArrayList<>();

    public synchronized void enqueue(PoisonMessage msg) {
        mQueue.add(msg);
    }

    public synchronized List<PoisonMessage> getMessages() {
        return new ArrayList<>(mQueue);
    }
}
