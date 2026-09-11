package com.slotsaloon.mobile.security.auth;

public class SessionContext {
    private static SessionContext sInstance;

    private String mUserId;
    private String mUserEmail;
    private String mUserName;
    private String mSalonId;
    private String mSalonSlug;
    private String mUserRole;

    private SessionContext() {}

    public static synchronized SessionContext getInstance() {
        if (sInstance == null) {
            sInstance = new SessionContext();
        }
        return sInstance;
    }

    public void setSession(String userId, String email, String name, String salonId, String salonSlug, String role) {
        mUserId = userId;
        mUserEmail = email;
        mUserName = name;
        mSalonId = salonId;
        mSalonSlug = salonSlug;
        mUserRole = role;
    }

    public boolean isAuthenticated() {
        return mUserId != null && !mUserId.isEmpty();
    }

    public String getUserId() { return mUserId; }
    public String getUserEmail() { return mUserEmail; }
    public String getUserName() { return mUserName; }
    public String getSalonId() { return mSalonId; }
    public String getSalonSlug() { return mSalonSlug; }
    public String getUserRole() { return mUserRole; }

    public void logout() {
        mUserId = null;
        mUserEmail = null;
        mUserName = null;
        mSalonId = null;
        mSalonSlug = null;
        mUserRole = null;
    }
}
