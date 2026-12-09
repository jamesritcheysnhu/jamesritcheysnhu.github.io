package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;
import java.util.List;

import com.zybooks.eventtracker.clientmodel.Event;

public interface EventListResponseCallback {
    void onGetAllSuccess (@NonNull List<Event> events, @NonNull String message);
    void onGetAllError (@NonNull List<Event> events, @NonNull String message);

    void onSearchSuccess (@NonNull List<Event> events, @NonNull String message);
    void onSearchError (@NonNull List<Event> events, @NonNull String message);

    void onDeleteSuccess (@NonNull String id, @NonNull String message);
    void onDeleteError (@NonNull String message);
}
