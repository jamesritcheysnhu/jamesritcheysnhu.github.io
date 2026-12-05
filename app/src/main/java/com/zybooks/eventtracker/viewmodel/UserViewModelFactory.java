package com.zybooks.eventtracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
//import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.zybooks.eventtracker.apiservice.RemoteUserRepository;
import com.zybooks.eventtracker.apiservice.UserResponseCallback;
//import com.zybooks.eventtracker.clientmodel.User;

public class UserViewModelFactory implements ViewModelProvider.Factory {
    private final Application mApp;
    private final RemoteUserRepository mRemoteRepo;
    //private final MutableLiveData<User> mUserData;
    //private final MutableLiveData<String> mMsgData;
    private final UserResponseCallback mUserCallback;

    /*
    public UserViewModelFactory(
            @NonNull Application app,
            @NonNull RemoteUserRepository remoteRepo,
            @NonNull MutableLiveData<User> userData,
            @NonNull MutableLiveData<String> msgData)
     */
    public UserViewModelFactory (
            @NonNull Application app,
            @NonNull RemoteUserRepository remoteRepo,
            @NonNull UserResponseCallback userCallback)
    {
        mApp = app;
        mRemoteRepo = remoteRepo;
        //mUserData = userData;
        //mMsgData = msgData;
        mUserCallback = userCallback;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(UserViewModel.class)) {
            //return (T)new UserViewModel(mApp, mRemoteRepo, mUserData, mMsgData);
            return (T)new UserViewModel(mApp, mRemoteRepo, mUserCallback);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
