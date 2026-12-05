package com.zybooks.eventtracker.view;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.apiservice.EventListResponseCallback;
import com.zybooks.eventtracker.clientmodel.Event;

import java.util.List;

// EventListCallback: updates LiveData (preferably upon API response)
class EventListCallback implements EventListResponseCallback {
    private final MutableLiveData<List<Event>> mEventListData;
    private final MutableLiveData<String> mMsgData;

    public EventListCallback(
            @NonNull MutableLiveData<List<Event>> eventListData,
            @NonNull MutableLiveData<String> msgData)
    {
        mEventListData = eventListData;
        mMsgData = msgData;
    }

    public void onGetAllSuccess(@NonNull List<Event> events, @NonNull String message) {
        mEventListData.setValue(events);
        mMsgData.setValue(message);
    }

    public void onGetAllError(@NonNull List<Event> events, @NonNull String message) {
        mEventListData.setValue(events);
        mMsgData.setValue(message);
    }

    public void onDeleteSuccess(@NonNull String message) {
        mMsgData.setValue(message);
    }

    public void onDeleteError(@NonNull String message) {
        mMsgData.setValue(message);
    }
}
