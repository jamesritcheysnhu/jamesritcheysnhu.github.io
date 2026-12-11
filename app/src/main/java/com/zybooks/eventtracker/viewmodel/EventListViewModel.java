package com.zybooks.eventtracker.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.apiservice.EventListResponseCallback;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;
import com.zybooks.eventtracker.backgroundservice.MessageMap;
//import com.zybooks.eventtracker.dbmodel.Event;
import com.zybooks.eventtracker.clientmodel.Event;

import java.util.List;
import java.util.Map;

public class EventListViewModel extends AndroidViewModel {
    // sMsgs: possible messages for the view
    private static Messages sMsgs;

    // mResponseCallback: injects LiveData into repo; callback executes when accessing repo
    private final EventListResponseCallback mResponseCallback;

    // mRemoteRepo: the remote API access point
    private final RemoteEventRepository mRemoteRepo;

    // mEventListData: persistent list data that lives across views
    private final MutableLiveData<List<Event>> mEventListData;

    // mMsgData: persistent message holder for displaying in view
    private final MutableLiveData<String> mMsgData;



    public EventListViewModel (
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo)
    {
        super(app);

        if (sMsgs == null) {
            sMsgs = new Messages();
        }

        mRemoteRepo = remoteRepo;
        mEventListData = new MutableLiveData<>();
        mMsgData = new MutableLiveData<>();
        mResponseCallback = new EventListCallback(mEventListData, mMsgData);
    }

    // eventListData: return a read-only LiveData list of events
    public @NonNull LiveData<List<Event>> eventListData () {
        return mEventListData;
    }

    // msgData: return a read-only LiveData message string
    public @NonNull LiveData<String> msgData () {
        return mMsgData;
    }

    // searchEvents: populate viewmodel with event list filtered by field and matching search term
    public void searchEvents (
            String searchTerm, List<String> fields, long startDate, long endDate)
    {
        mRemoteRepo.searchEvents(searchTerm, fields, startDate, endDate, mResponseCallback);
    }

    // getEvents: populate the viewmodel with a list of repo events
    public void getEvents () {
        mRemoteRepo.getEvents(mResponseCallback);
    }

    // deleteEvent: remove an Event from the repo
    public void deleteEvent (Event event) {
        mRemoteRepo.deleteEvent(event.remoteId, mResponseCallback);
    }

    // Messages: stores a map of name keys and non-UI string text values
    private static class Messages implements MessageMap {
        private final Map<String, String> mMessages;

        public Messages () {
            this.mMessages = Map.of(
                    "toast_unknown_error", "Unknown error"
            );
        }

        public String get(String key) {
            return mMessages.get(key);
        }
    }
}