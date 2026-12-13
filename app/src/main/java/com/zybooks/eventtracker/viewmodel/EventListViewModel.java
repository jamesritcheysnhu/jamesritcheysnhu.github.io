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
import java.util.Objects;
import java.util.regex.Pattern;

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
        // check for valid field, search term, and datetime inputs
        if (!isFields(fields)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_fields"));
        }
        else if (!isSearchTerm(searchTerm)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_search_term"));
        }
        else if (!isDatetime(startDate)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_start_date"));
        }
        else if (!isDatetime(endDate)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_end_date"));
        }
        else if (endDate < startDate) {
            mMsgData.setValue(sMsgs.get("toast_invalid_date_order"));
        }
        else {
            // validation successful, attempt search
            mRemoteRepo.searchEvents(searchTerm, fields, startDate, endDate, mResponseCallback);
        }
    }

    // getEvents: populate the viewmodel with a list of repo events
    public void getEvents () {
        mRemoteRepo.getEvents(mResponseCallback);
    }

    // deleteEvent: remove an Event from the repo
    public void deleteEvent (Event event) {
        if (!isValidObjectId(event.remoteId)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_id"));
        }
        else {
            mRemoteRepo.deleteEvent(event.remoteId, mResponseCallback);
        }
    }



    // validation

    private boolean isValidObjectId (String id) {
        // ensure object id is a 24 character hex string
        String pattern = "^[0-9a-fA-F]{24}$";

        return Pattern.matches(pattern, id);
    }

    private boolean isDatetime (long datetime) {
        return String.valueOf(datetime).length() == 13;
    }

    private boolean isSearchTerm (String searchTerm) {
        return searchTerm.length() < 513;
    }

    private boolean isField (String field) {
        return field.equals("title") || field.equals("location") || field.equals("description");
    }

    private boolean isFields (List<String> fields) {
        for (String field: fields) {
            if (!isField(field)) {
                return false;
            }
        }

        return true;
    }



    // Messages: stores a map of name keys and non-UI string text values
    private static class Messages implements MessageMap {
        private final Map<String, String> mMessages;

        public Messages () {
            this.mMessages = Map.of(
                    "toast_unknown_error", "Unknown error",
                    "toast_invalid_id", "no valid event id was provided",
                    "toast_invalid_fields", "field must contain zero or more of the " +
                            "strings: 'title', 'location', or 'description'",
                    "toast_invalid_search_term", "search term requires 0-512 characters",
                    "toast_invalid_start_date", "start date isn't valid Unix timestamp (ms)",
                    "toast_invalid_end_date", "end date isn't valid Unix timestamp (ms)",
                    "toast_invalid_date_order", "end date cannot be before start date"
            );
        }

        public String get(String key) {
            return mMessages.get(key);
        }
    }
}