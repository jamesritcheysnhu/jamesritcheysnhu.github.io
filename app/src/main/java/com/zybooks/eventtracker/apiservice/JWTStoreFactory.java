package com.zybooks.eventtracker.apiservice;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.zybooks.eventtracker.viewmodel.UserViewModel;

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
