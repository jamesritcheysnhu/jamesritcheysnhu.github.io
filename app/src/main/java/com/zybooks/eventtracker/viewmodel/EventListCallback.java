package com.zybooks.eventtracker.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.apiservice.EventListResponseCallback;
import com.zybooks.eventtracker.clientmodel.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// EventListCallback: updates LiveData (preferably upon API response)
class EventListCallback implements EventListResponseCallback {
    private final MutableLiveData<List<Event>> mEventListData;
    private final MutableLiveData<String> mMsgData;

    public EventListCallback (
            @NonNull MutableLiveData<List<Event>> eventListData,
            @NonNull MutableLiveData<String> msgData)
    {
        mEventListData = eventListData;
        mMsgData = msgData;
    }

    public void onGetAllSuccess (@NonNull List<Event> events, @NonNull String message) {
        mEventListData.postValue(new ArrayList<>(events));
        mMsgData.postValue(message);
    }

    public void onGetAllError (@NonNull List<Event> events, @NonNull String message) {
        mEventListData.postValue(new ArrayList<>(events));
        mMsgData.postValue(message);
    }

    public void onSearchSuccess (@NonNull List<Event> events, @NonNull String message) {
        mEventListData.postValue(new ArrayList<>(events));
        mMsgData.postValue(message);
    }

    public void onSearchError (@NonNull List<Event> events, @NonNull String message) {
        mEventListData.postValue(new ArrayList<>(events));
        mMsgData.postValue(message);
    }

    public void onDeleteSuccess (@NonNull String id, @NonNull String message) {
        // find the deleted event in the LiveData list by id and delete it manually
        Event deletedEvent = null;
        List<Event> newEventList =
                new ArrayList<Event>(Objects.requireNonNull(mEventListData.getValue()));

        for (Event event : newEventList) {
            if (event.remoteId.equals(id)) {
                deletedEvent = event;

                break;
            }
        }

        if (deletedEvent != null) {
            newEventList.remove(deletedEvent);
        }

        // post the LiveData
        mEventListData.postValue(newEventList);
        mMsgData.postValue(message);
    }

    public void onDeleteError (@NonNull String message) {
        mMsgData.postValue(message);
    }
}
