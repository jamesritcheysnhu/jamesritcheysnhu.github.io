package com.zybooks.eventtracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.zybooks.eventtracker.apiservice.EventResponseCallback;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;
import com.zybooks.eventtracker.clientmodel.Event;

import java.util.List;

public class EventListViewModelFactory implements ViewModelProvider.Factory {
    private final Application mApp;
    private final RemoteEventRepository mRemoteRepo;
    //private final MutableLiveData<Event> mEventData;
    //private final MutableLiveData<List<Event>> mEventListData;
    //private final MutableLiveData<String> mMsgData;
    //private final MutableLiveData<String> mRemoteIdData;
    private final EventResponseCallback mEventCallback;

    /*
    public EventListViewModelFactory(
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo,
            @NonNull MutableLiveData<Event> eventData,
            @NonNull MutableLiveData<List<Event>> eventListData,
            @NonNull MutableLiveData<String> msgData,
            @NonNull MutableLiveData<String> remoteIdData)
     */
    public EventListViewModelFactory (
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo,
            @NonNull EventResponseCallback eventCallback)
    {
        mApp = app;
        mRemoteRepo = remoteRepo;
        //mEventData = eventData;
        //mEventListData = eventListData;
        //mMsgData = msgData;
        //mRemoteIdData = remoteIdData;
        mEventCallback = eventCallback;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(EventListViewModel.class)) {
            //return (T)new EventListViewModel(
            //        mApp, mRemoteRepo, mEventData, mEventListData, mMsgData, mRemoteIdData);
            return (T)new EventListViewModel(mApp, mRemoteRepo, mEventCallback);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
