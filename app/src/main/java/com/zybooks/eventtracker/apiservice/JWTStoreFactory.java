package com.zybooks.eventtracker.apiservice;

import android.content.SharedPreferences;
import androidx.annotation.NonNull;

public class JWTStoreFactory {
    private final SharedPreferences mSharedPreferences;

    public JWTStoreFactory(SharedPreferences sharedPreferences) {
        mSharedPreferences = sharedPreferences;
    }

    @NonNull
    public EncryptedJWTStore create() {
        return EncryptedJWTStore.getInstance(mSharedPreferences);
    }
}
