package com.zybooks.eventtracker.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.zybooks.eventtracker.apiservice.EventListResponseCallback;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;
import com.zybooks.eventtracker.backgroundservice.MessageMap;
//import com.zybooks.eventtracker.dbmodel.Event;
import com.zybooks.eventtracker.clientmodel.Event;

import java.util.Map;

public class EventListViewModel extends AndroidViewModel {
    // sResponseCallback: injects LiveData into repo; callback executes when accessing repo
    private static EventListResponseCallback sResponseCallback;

    // mRemoteRepo: the remote API access point
    private static RemoteEventRepository mRemoteRepo;

    // sMsgs: possible messages for the view
    private static Messages sMsgs;

    public EventListViewModel (
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo,
            @NonNull EventListResponseCallback eventCallback)
    {
        super(app);

        mRemoteRepo = remoteRepo;

        if (sMsgs == null) {
            sMsgs = new Messages();
        }

        if (sResponseCallback == null) {
            sResponseCallback = eventCallback;
        }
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