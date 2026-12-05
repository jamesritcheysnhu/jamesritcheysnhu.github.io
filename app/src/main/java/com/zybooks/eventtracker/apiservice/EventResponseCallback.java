package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;
import java.util.List;

import com.zybooks.eventtracker.clientmodel.Event;

public interface EventResponseCallback {
    void onGetSuccess(@NonNull Event event, @NonNull String message);
    void onGetError(@NonNull Event event, @NonNull String message);

    void onCreateSuccess(@NonNull Event event, @NonNull String message);
    void onCreateError(@NonNull Event event, @NonNull String message);

    void onUpdateSuccess(@NonNull Event event, @NonNull String message);
    void onUpdateError(@NonNull Event event, @NonNull String message);
}
