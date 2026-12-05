package com.zybooks.eventtracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.zybooks.eventtracker.apiservice.EventListResponseCallback;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;


public class EventListViewModelFactory implements ViewModelProvider.Factory {
    // mApp: the Application object
    private final Application mApp;

    // mRemoteRepo: the remote repository
    private final RemoteEventRepository mRemoteRepo;

    // mEventCallback: the view-related methods executed upon viewmodel action
    private final EventListResponseCallback mEventListCallback;

    public EventListViewModelFactory (
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo,
            @NonNull EventListResponseCallback eventCallback)
    {
        mApp = app;
        mRemoteRepo = remoteRepo;
        mEventListCallback = eventCallback;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(EventListViewModel.class)) {
            return (T)new EventListViewModel(mApp, mRemoteRepo, mEventListCallback);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
