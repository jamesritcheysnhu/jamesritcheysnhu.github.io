package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;

import com.zybooks.eventtracker.clientmodel.User;

public interface UserResponseCallback {
    void onSuccess(@NonNull User user, @NonNull String message);
    void onValidationError(@NonNull User user, @NonNull String message);
    void onError(@NonNull User user, @NonNull String message);
}
