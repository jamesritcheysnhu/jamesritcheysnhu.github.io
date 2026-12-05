package com.zybooks.eventtracker.view;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.apiservice.EventResponseCallback;
import com.zybooks.eventtracker.clientmodel.Event;

import java.util.List;

// EventCallback: updates LiveData (preferably upon API response)
class EventCallback implements EventResponseCallback {
    private final MutableLiveData<List<Event>> mEventListData;
    private final MutableLiveData<Event> mEventData;
    private final MutableLiveData<String> mRemoteId;
    private final MutableLiveData<String> mMsgData;

    public EventCallback(
            @NonNull MutableLiveData<List<Event>> eventListData,
            @NonNull MutableLiveData<Event> eventData,
            @NonNull MutableLiveData<String> remoteIdData,
            @NonNull MutableLiveData<String> msgData)
    {
        mEventListData = eventListData;
        mEventData = eventData;
        mRemoteId = remoteIdData;
        mMsgData = msgData;
    }

    public void onCreateSuccess(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onCreateError(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onGetAllSuccess(@NonNull List<Event> events, @NonNull String message) {
        mEventListData.setValue(events);
        mMsgData.setValue(message);
    }

    public void onGetAllError(@NonNull List<Event> events, @NonNull String message) {
        mEventListData.setValue(events);
        mMsgData.setValue(message);
    }

    public void onGetSuccess(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onGetError(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onUpdateSuccess(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onUpdateError(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onDeleteSuccess(@NonNull String remoteId, @NonNull String message) {
        mRemoteId.setValue(remoteId);
        mMsgData.setValue(message);
    }

    public void onDeleteError(@NonNull String remoteId, @NonNull String message) {
        mRemoteId.setValue(remoteId);
        mMsgData.setValue(message);
    }
}
