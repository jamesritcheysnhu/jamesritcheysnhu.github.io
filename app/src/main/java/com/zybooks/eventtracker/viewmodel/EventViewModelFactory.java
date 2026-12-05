package com.zybooks.eventtracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.zybooks.eventtracker.apiservice.EventResponseCallback;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;

public class EventViewModelFactory implements ViewModelProvider.Factory {
    // mApp: the Application object
    private final Application mApp;

    // mRemoteRepo: the remote repository
    private final RemoteEventRepository mRemoteRepo;

    // mEventCallback: the view-related methods executed upon viewmodel action
    private final EventResponseCallback mEventCallback;

    public EventViewModelFactory (
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo,
            @NonNull EventResponseCallback eventCallback)
    {
        mApp = app;
        mRemoteRepo = remoteRepo;
        mEventCallback = eventCallback;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(EventViewModel.class)) {
            return (T)new EventViewModel(mApp, mRemoteRepo, mEventCallback);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
