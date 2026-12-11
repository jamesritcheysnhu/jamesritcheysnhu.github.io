package com.zybooks.eventtracker.view;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.zybooks.eventtracker.R;
import com.zybooks.eventtracker.apiservice.EncryptedJWTStore;
import com.zybooks.eventtracker.apiservice.JWTStoreFactory;
import com.zybooks.eventtracker.apiservice.RemoteEventRepository;
import com.zybooks.eventtracker.backgroundservice.EventNotificationWorker;
//import com.zybooks.eventtracker.dbmodel.Event;
import com.zybooks.eventtracker.clientmodel.Event;
import com.zybooks.eventtracker.viewmodel.EventViewModel;
import com.zybooks.eventtracker.viewmodel.EventViewModelFactory;

import java.util.concurrent.TimeUnit;

public class EventEditFragment extends Fragment {
    // ARG_EVENT_ID: the Bundle tag for the incoming Event id
    public static final String ARG_EVENT_ID = "event_id";

    // mEventViewModel: the view data source
    private EventViewModel mEventViewModel;

    // mEventId: the incoming event id
    private String mEventId;



    // mHasEdits: informs the observer that the data has been modified from its initial form
    private boolean mHasEdits;

    public EventEditFragment () {
        // Required empty public constructor
    }

    @Override
    public void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView (
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        // inflate the layout for this fragment
        View rootView = inflater.inflate(R.layout.fragment_event_edit, container, false);

        // initialize edit state
        mHasEdits = false;

        // set up repository with encrypted JWT keystore located in shared preferences
        Application app = requireActivity().getApplication();
        final SharedPreferences sharedPreferences =
                app.getSharedPreferences(
                        app.getString(R.string.pref_file_name), Context.MODE_PRIVATE);
        JWTStoreFactory jwtStoreFactory = new JWTStoreFactory(sharedPreferences);
        EncryptedJWTStore jwtStore = jwtStoreFactory.create();
        RemoteEventRepository remoteRepo = new RemoteEventRepository(jwtStore);

        // set up viewmodel
        EventViewModelFactory factory =
                new EventViewModelFactory(app, remoteRepo);
        mEventViewModel =
                new ViewModelProvider(this, factory).get(EventViewModel.class);

        return rootView;
    }

    @Override
    public void onViewCreated (@NonNull View rootView, @Nullable Bundle savedInstanceState) {
        // observe LiveData for Event changes
        LiveData<Event> eventData = mEventViewModel.eventData();

        eventData.observe(
                getViewLifecycleOwner(),
                new Observer<Event>() {
                    @Override
                    public void onChanged (Event eventOutput) {
                        // populate the views if there is an event to be edited
                        if (eventData.isInitialized() && !mHasEdits) {
                            if (eventOutput == null) {
                                return;
                            }

                            // set title
                            EditText titleEditText = rootView.findViewById(R.id.input_event_title);
                            titleEditText.setText(eventOutput.title);

                            // set location
                            EditText locationEditText =
                                    rootView.findViewById(R.id.input_event_location);
                            locationEditText.setText(eventOutput.location);

                            // datetime must be converted from Unix time to DatePicker & TimePicker values
                            DatePicker date = rootView.findViewById(R.id.input_event_date);
                            TimePicker time = rootView.findViewById(R.id.input_event_time);
                            EventViewModel.setPickersFromTimestamp(
                                    eventOutput.datetime, date, time);

                            // set description
                            EditText descriptionEditText =
                                    rootView.findViewById(R.id.input_event_description);
                            descriptionEditText.setText(eventOutput.description);

                            return;
                        }

                        // if updating, remove the old notification before creating a new one
                        if (!mEventId.isEmpty()) {
                            removeEventNotification(eventOutput.remoteId);
                        }

                        // create a new notification for event whether new or updated
                        createEventNotification(eventOutput);

                        // navigate back to event list
                        Navigation.findNavController(rootView).navigateUp();
                    }
                }
        );

        LiveData<String> msgData = mEventViewModel.msgData();

        msgData.observe(
                getViewLifecycleOwner(),
                new Observer<String>() {
                    @Override
                    public void onChanged (String msgOutput) {
                        // show error stating the user does not exist or is otherwise invalid
                        String msg = msgData.getValue();

                        if ((msg != null) && !msg.isEmpty()) {
                            createToast(rootView, msg).show();
                        }
                    }
                }
        );

        // TODO: data binding would be a cleaner alternative to the following
        // add click callback to 'save event' button
        FloatingActionButton saveEventButton =
                (FloatingActionButton)rootView.findViewById(R.id.save_event_button);

        saveEventButton.setOnClickListener(buttonView -> {
            // set title
            EditText titleEditText = rootView.findViewById(R.id.input_event_title);
            String title = titleEditText.getText().toString();

            // validate form
            // TODO: validate all fields
            // TODO: update: validate in viewmodel, call the callback, and the toast will be
            //       created by the observer
            if (title.isEmpty()) {
                createToast(rootView, getString(R.string.toast_empty_title)).show();

                return;
            }

            // set location
            EditText locationEditText = rootView.findViewById(R.id.input_event_location);
            String location = locationEditText.getText().toString();

            // datetime must be converted from Unix time to DatePicker and TimePicker values
            DatePicker date = rootView.findViewById(R.id.input_event_date);
            TimePicker time = rootView.findViewById(R.id.input_event_time);
            long datetime = EventViewModel.convertPickersToTimestamp(date, time);

            // set description
            EditText descriptionEditText = rootView.findViewById(R.id.input_event_description);
            String description = descriptionEditText.getText().toString();

            // create the input event
            Event newEvent = Event.createDefault();

            // let the observer know that changes have been made when calling create or update
            mHasEdits = true;

            // if event does not exist, create one
            if (mEventId.isEmpty()) {
                newEvent.title = title;
                newEvent.location = location;
                newEvent.datetime = datetime;
                newEvent.description = description;

                mEventViewModel.createEvent(newEvent);
            }
            else {
                // superimpose existing event over new default event, and overwrite with new input
                Event existingEvent = mEventViewModel.eventData().getValue();

                if (existingEvent == null) {
                    return;
                }

                newEvent.copyFrom(existingEvent);

                newEvent.title = title;
                newEvent.location = location;
                newEvent.datetime = datetime;
                newEvent.description = description;

                mEventViewModel.updateEvent(newEvent);
            }
        });

        // initialize edit state to false
        mHasEdits = false;

        // get the event ID from the fragment arguments and get the Event
        Bundle args = getArguments();
        mEventId = (args != null) ? args.getString(ARG_EVENT_ID, "") : "";

        if (!mEventId.isEmpty()) {
            mEventViewModel.getEvent(mEventId);
        }
    }

    private void createEventNotification (Event event) {
        long delay = event.datetime - System.currentTimeMillis();

        // if event has past, do nothing
        if (delay <= 0) {
            return;
        }

        Data data = new Data.Builder()
            .putString(EventNotificationWorker.KEY_TITLE, event.title)
            .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(EventNotificationWorker.class)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("event_" + event.remoteId)
            .build();

        WorkManager.getInstance(requireContext()).enqueue(request);
    }

    private void removeEventNotification (String id) {
        WorkManager.getInstance(requireContext()).cancelAllWorkByTag("event_" + id);
    }

    // createToast: display a toast message given a string message value
    private Toast createToast (View rootView, String msg) {
        return Toast.makeText(
                rootView.getContext(),
                msg,
                Toast.LENGTH_SHORT);
    }
}