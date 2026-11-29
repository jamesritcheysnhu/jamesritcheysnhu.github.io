package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;
import java.util.List;

import com.zybooks.eventtracker.clientmodel.Event;

public interface EventResponseCallback {
    void onCreateSuccess(@NonNull Event event, @NonNull String message);
    void onCreateError(@NonNull Event event, @NonNull String message);

    void onGetAllSuccess(@NonNull List<Event> events, @NonNull String message);
    void onGetAllError(@NonNull List<Event> events, @NonNull String message);

    void onGetSuccess(@NonNull Event event, @NonNull String message);
    void onGetError(@NonNull Event event, @NonNull String message);

    void onUpdateSuccess(@NonNull Event event, @NonNull String message);
    void onUpdateError(@NonNull Event event, @NonNull String message);

    void onDeleteSuccess(@NonNull String remoteId, @NonNull String message);
    void onDeleteError(@NonNull String remoteId, @NonNull String message);
}
