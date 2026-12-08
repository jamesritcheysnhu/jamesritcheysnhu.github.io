package com.zybooks.eventtracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.zybooks.eventtracker.apiservice.RemoteUserRepository;



public class UserViewModelFactory implements ViewModelProvider.Factory {
    private final Application mApp;
    private final RemoteUserRepository mRemoteRepo;



    public UserViewModelFactory (
            @NonNull Application app,
            @NonNull RemoteUserRepository remoteRepo)
    {
        mApp = app;
        mRemoteRepo = remoteRepo;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(UserViewModel.class)) {
            return (T)new UserViewModel(mApp, mRemoteRepo);
        }

        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
