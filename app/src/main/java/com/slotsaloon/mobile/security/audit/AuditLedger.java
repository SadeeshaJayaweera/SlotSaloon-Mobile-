package com.slotsaloon.mobile.security.audit;

import android.content.Context;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.slotsaloon.mobile.security.storage.SecureStorage;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class AuditLedger {
    private static final String STORAGE_KEY = "slotsaloon_audit_ledger_chain";
    public static final String GENESIS_HASH = "0000000000000000000000000000000000000000000000000000000000000000";

    private static AuditLedger sInstance;
    private final SecureStorage mStorage;
    private final List<AuditLogEntry> mEntries;
    private final Gson mGson = new Gson();

    private AuditLedger(Context context) {
        mStorage = SecureStorage.getInstance(context);
        mEntries = loadLedger();
        if (mEntries.isEmpty()) {
            // Genesis Entry
            AuditLogEntry genesis = new AuditLogEntry(
                    0,
                    System.currentTimeMillis(),
                    "GENESIS",
                    "SYSTEM",
                    "ROOT",
                    "SlotSaloon Enterprise Mobile Audit Chain Initialized",
                    GENESIS_HASH
            );
            mEntries.add(genesis);
            saveLedger();
        }
    }

    public static synchronized AuditLedger getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new AuditLedger(context);
        }
        return sInstance;
    }

    private List<AuditLogEntry> loadLedger() {
        String json = mStorage.getString(STORAGE_KEY, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<AuditLogEntry>>() {}.getType();
        return mGson.fromJson(json, type);
    }

    private void saveLedger() {
        String json = mGson.toJson(mEntries);
        mStorage.putString(STORAGE_KEY, json);
    }

    public synchronized AuditLogEntry recordEvent(String action, String actorId, String resourceId, String details) {
        AuditLogEntry last = mEntries.get(mEntries.size() - 1);
        long newIndex = last.index + 1;
        AuditLogEntry newEntry = new AuditLogEntry(
                newIndex,
                System.currentTimeMillis(),
                action,
                actorId,
                resourceId,
                details,
                last.currentHash
        );
        mEntries.add(newEntry);
        saveLedger();
        return newEntry;
    }

    public synchronized boolean verifyLedgerIntegrity() {
        if (mEntries.isEmpty()) return false;
        if (!GENESIS_HASH.equals(mEntries.get(0).previousHash)) return false;

        for (int i = 1; i < mEntries.size(); i++) {
            AuditLogEntry current = mEntries.get(i);
            AuditLogEntry previous = mEntries.get(i - 1);

            if (!current.previousHash.equals(previous.currentHash)) {
                return false;
            }
            if (!current.currentHash.equals(current.calculateHash())) {
                return false;
            }
        }
        return true;
    }

    public synchronized List<AuditLogEntry> getEntries() {
        return new ArrayList<>(mEntries);
    }
}
