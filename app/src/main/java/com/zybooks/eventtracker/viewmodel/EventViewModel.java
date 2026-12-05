package com.zybooks.eventtracker.viewmodel;

import android.app.Application;
import android.widget.DatePicker;
import android.widget.TimePicker;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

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

// TODO: datetime helper functions should be factored out into their own class
public class EventViewModel extends AndroidViewModel {
    // sResponseCallback: injects LiveData into repo; callback executes when accessing repo
    private static EventResponseCallback sResponseCallback;

    // mRemoteRepo: the remote API access point
    private static RemoteEventRepository mRemoteRepo;

    // sMsgs: possible messages for the view
    private static Messages sMsgs;

    public EventViewModel(
            @NonNull Application app,
            @NonNull RemoteEventRepository remoteRepo,
            @NonNull EventResponseCallback eventCallback)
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

    //public Event addEvent(
    //        String title, String location, long timestamp, String description)
    //{
    public void createEvent(Event event) {
        // TODO: perform input validation

        //if (title.isEmpty()) {
        //    return null;
        //}

        Event newEvent = Event.createDefault();

        //newEvent.title = title;
        //newEvent.location = location;
        //newEvent.datetime = timestamp;
        //newEvent.description = description;
        //mEventRepo.addEvent(newEvent);
        newEvent.title = event.title;
        newEvent.location = event.location;
        newEvent.datetime = event.datetime;
        newEvent.description = event.description;

        mRemoteRepo.createEvent(event, sResponseCallback);
    }

    // getEvent: loads the initial event for editing
    //public Event getEvent(int id) {
    //    return mEventRepo.getEvent(id);
    //}
    public void getEvent(String remoteId) {
        mRemoteRepo.getEvent(remoteId, sResponseCallback);
    }

    // updateEvent: stores the edits made to the Event
    //public void updateEvent(Event event) {
    //    mEventRepo.updateEvent(event);
    //}
    public void updateEvent(Event event) {
            // TODO: perform input validation

            mRemoteRepo.updateEvent(event.remoteId, event, sResponseCallback);
    }

    // convertPickersToTimestamp: converts mm/dd/yy pickers to storable datetime value
    public static long convertPickersToTimestamp(DatePicker date, TimePicker time) {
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
    public static void setPickersFromTimestamp(long timestamp, DatePicker date, TimePicker time) {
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
    public static String convertTimestampToString(long timestamp) {
        Date date = new Date(timestamp);

        // format date
        SimpleDateFormat formatter = new SimpleDateFormat(
            "MM/dd/yy hh:mm a", Locale.getDefault());

        return formatter.format(date);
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
