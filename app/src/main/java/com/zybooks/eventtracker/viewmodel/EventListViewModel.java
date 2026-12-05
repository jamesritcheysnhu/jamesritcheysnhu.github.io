package com.zybooks.eventtracker.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.apiservice.EventResponseCallback;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;
import com.zybooks.eventtracker.backgroundservice.MessageMap;
import com.zybooks.eventtracker.clientmodel.Event;
//import com.zybooks.eventtracker.dbmodel.Event;
//import com.zybooks.eventtracker.view.EventCallback;

import java.util.List;
import java.util.Map;

public class EventListViewModel extends AndroidViewModel {
    // sResponseCallback: injects LiveData into repo; callback executes when accessing repo
    private static EventResponseCallback sResponseCallback;

    // mRemoteRepo: the remote API access point
    private static RemoteEventRepository mRemoteRepo;

    // mEventRepo: the local (offline) data repository
    //private final ClientRepository mEventRepo;  // TODO: remove; deprecated (temporarily)

    // mEventListLiveData: list of events connected to the view
    //public List<Event> mEventListLiveData;  // TODO: remove; deprecated

    // sEventsData: stores LiveData for a list of events
    private static MutableLiveData<List<Event>> sEventsData;

    // sEventData: stores LiveData for a single event of interest
    private static MutableLiveData<Event> sEventData;

    // sRemoteIdData: stores LiveData for a single event id of interest
    private static MutableLiveData<String> sRemoteIdData;

    // sMsgs: possible messages for the view
    private static Messages sMsgs;

    //mMsgData: error/status message sent to the view
    private static MutableLiveData<String> sMsgData;

    /*
    public EventListViewModel(
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo,
            @NonNull MutableLiveData<Event> eventData,
            @NonNull MutableLiveData<List<Event>> eventListData,
            @NonNull MutableLiveData<String> msgData,
            @NonNull MutableLiveData<String> remoteIdData)
     */
    public EventListViewModel (
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo,
            @NonNull EventResponseCallback eventCallback)
    {
        super(app);

        mRemoteRepo = remoteRepo;

        //if (sEventsData == null) {
        //    sEventsData = eventListData;
        //}

        //if (sEventData == null) {
        //    sEventData = eventData;
        //}

        //if (sRemoteIdData == null) {
        //    sRemoteIdData = remoteIdData;
        //}

        if (sMsgs == null) {
            sMsgs = new Messages();
        }

        //if (sMsgData == null) {
        //    sMsgData = msgData;
        //}

        if (sResponseCallback == null) {
        //    sResponseCallback = new EventCallback(sEventsData, sEventData, sRemoteIdData, sMsgData);
            sResponseCallback = eventCallback;
        }

        //mEventRepo = ClientRepository.getInstance(app.getApplicationContext());  // TODO: remove; using remote-only storage for time being
        //mEventListLiveData = mEventRepo.getEvents();  // TODO: remove; initial request should be performed by view
    }

    public void getEvents() {
        // attempt API call:
        // - if API call succeeds, performs callback that updates LiveData output
        // - if fails, set general error and set empty User
        //try {
            mRemoteRepo.getEvents(sResponseCallback);
        //}
        //catch (Exception ex) {
        //    if (!sEventsData.isInitialized()) {
        //        sEventsData.setValue(new ArrayList<>());
        //    }

        //    if (!sMsgData.isInitialized()) {
        //        sMsgData.setValue(sMsgs.get("toast_unknown_error"));
        //    }
        //}
    }

    public void deleteEvent(Event event) {
        //mEventRepo.deleteEvent(event);  // TODO: remove
        //try {
            mRemoteRepo.deleteEvent(event.remoteId, sResponseCallback);
        //}
        //catch (Exception ex) {
        //    // TODO: check if rollback is needed
        //    if (!sMsgData.isInitialized()) {
        //        sMsgData.setValue(sMsgs.get("toast_unknown_error"));
        //    }
        //}
    }

    // Messages: stores a map of name keys and non-UI string text values
    private static class Messages implements MessageMap {
        private final Map<String, String> mMessages;

        public Messages() {
            this.mMessages = Map.of(
                    "toast_unknown_error", "Unknown error"
            );
        }

        public String get(String key) {
            return mMessages.get(key);
        }
    }
}