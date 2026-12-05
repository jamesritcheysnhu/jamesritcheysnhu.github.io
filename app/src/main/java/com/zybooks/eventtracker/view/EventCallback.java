package com.zybooks.eventtracker.view;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.apiservice.EventResponseCallback;
import com.zybooks.eventtracker.clientmodel.Event;



// EventCallback: updates LiveData (preferably upon API response)
class EventCallback implements EventResponseCallback {
    private final MutableLiveData<Event> mEventData;
    private final MutableLiveData<String> mMsgData;

    public EventCallback(
            @NonNull MutableLiveData<Event> eventData,
            @NonNull MutableLiveData<String> msgData)
    {
        mEventData = eventData;
        mMsgData = msgData;
    }

    public void onCreateSuccess(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onCreateError(@NonNull Event event, @NonNull String message) {
        //mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onGetSuccess(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onGetError(@NonNull Event event, @NonNull String message) {
        //mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onUpdateSuccess(@NonNull Event event, @NonNull String message) {
        mEventData.setValue(event);
        mMsgData.setValue(message);
    }

    public void onUpdateError(@NonNull Event event, @NonNull String message) {
        //mEventData.setValue(event);
        mMsgData.setValue(message);
    }
}
