package com.zybooks.eventtracker.viewmodel;

import android.app.Application;
import android.util.Log;
import android.widget.DatePicker;
import android.widget.TimePicker;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.zybooks.eventtracker.apiservice.EventResponseCallback;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;
import com.zybooks.eventtracker.backgroundservice.MessageMap;
//import com.zybooks.eventtracker.dbmodel.Event;
//import com.zybooks.eventtracker.dbservice.ClientRepository;
import com.zybooks.eventtracker.clientmodel.Event;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

// TODO: datetime helper functions should be factored out into their own class
public class EventViewModel extends AndroidViewModel {
    // sMsgs: possible messages for the view
    private static Messages sMsgs;

    // mResponseCallback: injects LiveData into repo; callback executes when accessing repo
    private final EventResponseCallback mResponseCallback;

    // mRemoteRepo: the remote API access point
    private final RemoteEventRepository mRemoteRepo;

    // mEventData: persistent Event for interacting w/ view
    private final MutableLiveData<Event> mEventData;

    // mMsgData: persistent message holder for displaying in view
    private final MutableLiveData<String> mMsgData;



    public EventViewModel (
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo)
    {
        super(app);

        if (sMsgs == null) {
            sMsgs = new Messages();
        }

        mRemoteRepo = remoteRepo;
        mEventData = new MutableLiveData<>();
        mMsgData = new MutableLiveData<>();
        mResponseCallback = new EventCallback(mEventData, mMsgData);
    }

    // eventData: return a read-only LiveData Event object
    public @NonNull LiveData<Event> eventData () {
        return mEventData;
    }

    // msgData: return a read-only LiveData message string
    public @NonNull LiveData<String> msgData () {
        return mMsgData;
    }

    // createEvent: send a valid event to the repo or return a validation message
    public void createEvent (Event event) {
        if (event == null) {
            mResponseCallback.onUpdateError(Event.createDefault(), sMsgs.get("toast_unknown_error"));

            return;
        }

        // perform basic input validation
        // TODO: create view fields and matching data to provide multiple errors to the user at once
        if (!isTitle(event.title)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_title"));
        }
        else if (!isLocation(event.location)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_location"));
        }
        else if (!isDatetime(event.datetime)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_datetime"));
        }
        else if (!isDescription(event.description)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_description"));
        }
        else {
            Event newEvent = Event.createDefault();

            newEvent.title = event.title;
            newEvent.location = event.location;
            newEvent.datetime = event.datetime;
            newEvent.description = event.description;

            mRemoteRepo.createEvent(event, mResponseCallback);
        }
    }

    // getEvent: loads the initial event for editing
    public void getEvent (String remoteId) {
        if (!isValidObjectId(remoteId)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_id"));
        }
        else {
            mRemoteRepo.getEvent(remoteId, mResponseCallback);
        }
    }

    // updateEvent: stores the edits made to the Event
    public void updateEvent (Event event) {
        if (event == null) {
            mResponseCallback.onUpdateError(Event.createDefault(), sMsgs.get("toast_unknown_error"));

            return;
        }

        // perform basic input validation
        if (!isValidObjectId(event.remoteId)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_id"));
        }
        if (!isTitle(event.title)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_title"));
        }
        else if (!isLocation(event.location)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_location"));
        }
        else if (!isDatetime(event.datetime)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_datetime"));
        }
        else if (!isDescription(event.description)) {
            mMsgData.setValue(sMsgs.get("toast_invalid_description"));
        }
        else {
            // validation successful, attempt update
            mRemoteRepo.updateEvent(event.remoteId, event, mResponseCallback);
        }
    }

    // convertPickersToTimestamp: converts mm/dd/yy pickers to storable datetime value
    public static long convertPickersToTimestamp (DatePicker date, TimePicker time) {
        int year = date.getYear();
        int month = date.getMonth();
        int day = date.getDayOfMonth();
        int hour = time.getHour();
        int minute = time.getMinute();

        // set the calendar
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, hour, minute, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // return the time in milliseconds since the Unix epoch
        return calendar.getTimeInMillis();
    }

    // setPickersFromTimestamp: takes get() timestamp data and sets the pickers (mm/dd/yy)
    public static void setPickersFromTimestamp (long timestamp, DatePicker date, TimePicker time) {
        // set the calendar with the timestamp
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);

        // get the constituent calendar values
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        // set the Android controls using the constituent values
        date.updateDate(year, month, day);
        time.setHour(hour);
        time.setMinute(minute);
    }

    // outputs datetime data to a view-friendly format
    public static String convertTimestampToString (long timestamp) {
        Date date = new Date(timestamp);

        // format date
        SimpleDateFormat formatter = new SimpleDateFormat(
            "MM/dd/yy hh:mm a", Locale.getDefault());

        return formatter.format(date);
    }



    // validation
    private boolean isValidObjectId (String id) {
        if (id == null) {
            return false;
        }

        // ensure object id is a 24 character hex string
        String pattern = "^[0-9a-fA-F]{24}$";

        return Pattern.matches(pattern, id);
    }

    private boolean isTitle (String title) {
        return (title != null) && !title.isEmpty() && (title.length() < 65);
    }

    private boolean isLocation (String location) {
        return location.length() < 257;
    }

    private boolean isDatetime (long datetime) {
        return String.valueOf(datetime).length() == 13;
    }

    private boolean isDescription (String description) {
        return description.length() < 513;
    }

    // Messages: stores a map of name keys and non-UI string text values
    private static class Messages implements MessageMap {
        private final Map<String, String> mMessages;

        public Messages() {
            this.mMessages = Map.of(
                    "toast_unknown_error", "Unknown error",
                    "toast_invalid_id", "Id must be in 24 char hex format",
                    "toast_invalid_title", "Title can't be blank or have more than 64 chars",
                    "toast_invalid_location", "Location can't have more than 256 chars",
                    "toast_invalid_datetime", "Datetime must be in Unix timestamp ms format",
                    "toast_invalid_description", "Description can't have more than 512 chars"
            );
        }

        public String get(String key) {
            return mMessages.get(key);
        }
    }
}
