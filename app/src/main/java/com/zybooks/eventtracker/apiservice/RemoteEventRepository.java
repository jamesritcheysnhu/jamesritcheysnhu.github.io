package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;

import com.zybooks.eventtracker.clientmodel.Event;
import com.zybooks.eventtracker.networkmodel.CreateEventRequest;
import com.zybooks.eventtracker.networkmodel.DeleteEventResponse;
import com.zybooks.eventtracker.networkmodel.EventResponse;
import com.zybooks.eventtracker.networkmodel.EventsResponse;
import com.zybooks.eventtracker.networkmodel.NetEvent;
import com.zybooks.eventtracker.networkmodel.UpdateEventRequest;

import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.moshi.MoshiConverterFactory;

// TODO: for all error states, pass to callback either:
//       - original request/path should be returned for upsert,
//       - the id for get and delete,
//       - or empty list for getAll
//       these states may or may not update the view depending on what its needs are
public class RemoteEventRepository extends RemoteRepository {
    // mEventApi: the JSON API
    private final EventApi mEventApi;

    public RemoteEventRepository (@NonNull EncryptedJWTStore encryptedJWTStore) {
        super(encryptedJWTStore);

        // TODO: base url routes to localhost in dev, switch to network url in production
        // listen on localhost on port 3000
        // interceptors:
        // https://www.makrosites.com/android-development/retrofit-rest-api-jwt-android/
        // authInterceptor: injects the JWT into header
        AuthInterceptor authInterceptor = new AuthInterceptor(encryptedJWTStore);

        // logInterceptor: intercepts network traffic
        HttpLoggingInterceptor logInterceptor = new HttpLoggingInterceptor();
        logInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // client: the http stack
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(logInterceptor)
                .build();

        // retrofit: API access, data adapters
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/events/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build();

        // create API
        mEventApi = retrofit.create(EventApi.class);
    }

    public void createEvent (@NonNull Event event, @NonNull EventResponseCallback eventCallback) {
        // create the POST request object
        CreateEventRequest createRequest =
                new CreateEventRequest(
                        event.title, event.location, event.datetime, event.description);

        // set API function handle
        Call<EventResponse> call = mEventApi.createUserEvent(createRequest);

        // create a background thread
        call.enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse (
                    @NonNull Call<EventResponse> call, @NonNull Response<EventResponse> res)
            {
                boolean isAllOK =
                        isEventResponseOK(res) && isEventOK(res) && isEventMsgOK(res);

                Event newEvent;
                String newMsg;

                // TODO: event does not currently have a local id so set to 0
                //       this will change when the local db storage is reimplemented
                if (isAllOK) {
                    newEvent = createDomainEventFromResponse(res.body().event);
                    newMsg = res.body().msg;

                    // notify client of successful Event creation
                    eventCallback.onCreateSuccess(newEvent, newMsg);
                }
                else {
                    // use request event
                    newEvent = Event.createDefault();
                    newEvent.copyFrom(event);

                    // client-side message; value dependent on status
                    String clientMsg = "";

                    if (!isEventResponseOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_bad_req");
                    }
                    else if (!isEventBodyOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_body");
                    }
                    else if (!isEventOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_event");
                    }

                    // create error message
                    String unknownServerMsg = sMsgs.get("toast_user_response_unknown");
                    String serverMsg = (isEventMsgOK(res)) ? res.body().msg : unknownServerMsg;
                    newMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventCallback.onCreateError(newEvent, newMsg);
                }
            }

            @Override
            public void onFailure (@NonNull Call<EventResponse> call, @NonNull Throwable t) {
                // use request event
                Event newEvent = Event.createDefault();
                newEvent.copyFrom(event);

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                String newMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventCallback.onCreateError(newEvent, newMsg);
            }
        });
    }

    public void searchEvents (
            @NonNull List<String> fields,
            @NonNull String searchTerm,
            long startDate,
            long endDate,
            @NonNull EventListResponseCallback eventListCallback)
    {
        Call<EventsResponse> call =
                mEventApi.searchUserEvents(fields, searchTerm, startDate, endDate);

        // create a background thread
        call.enqueue(new Callback<EventsResponse>() {
            @Override
            public void onResponse (
                    @NonNull Call<EventsResponse> call, @NonNull Response<EventsResponse> res)
            {
                boolean isAllOK =
                        isEventsBodyOK(res)
                                && isEventsOK(res)
                                && isEventsResponseOK(res)
                                && isEventsMsgOK(res);

                List<Event> newEvents;
                String newMsg;

                if (isAllOK) {
                    newEvents = createDomainEventsFromResponse(res.body().events);
                    newMsg = res.body().msg;

                    // notify client of successful get operation
                    eventListCallback.onSearchSuccess(newEvents, newMsg);
                }
                else {
                    // use default empty list
                    newEvents = new ArrayList<>();

                    // client-side message; value dependent on status
                    String clientMsg = "";

                    if (!isEventsResponseOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_bad_req");
                    }
                    else if (!isEventsBodyOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_body");
                    }

                    // create error message
                    String unknownServerMsg = sMsgs.get("toast_user_response_unknown");
                    String serverMsg = (isEventsMsgOK(res)) ? res.body().msg : unknownServerMsg;
                    newMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventListCallback.onSearchError(newEvents, newMsg);
                }
            }

            @Override
            public void onFailure (@NonNull Call<EventsResponse> call, @NonNull Throwable t) {
                // use default empty list
                List<Event> newEvents = new ArrayList<>();

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                String newMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventListCallback.onSearchError(newEvents, newMsg);
            }
        });
    }

    public void getEvents (@NonNull EventListResponseCallback eventListCallback) {
        // set API function handle
        Call<EventsResponse> call = mEventApi.getUserEvents();

        // create a background thread
        call.enqueue(new Callback<EventsResponse>() {
            @Override
            public void onResponse (
                    @NonNull Call<EventsResponse> call, @NonNull Response<EventsResponse> res)
            {
                boolean isAllOK =
                        isEventsBodyOK(res)
                                && isEventsOK(res)
                                && isEventsResponseOK(res)
                                && isEventsMsgOK(res);

                List<Event> newEvents;
                String newMsg;

                if (isAllOK) {
                    newEvents = createDomainEventsFromResponse(res.body().events);
                    newMsg = res.body().msg;

                    // notify client of successful get operation
                    eventListCallback.onGetAllSuccess(newEvents, newMsg);
                }
                else {
                    // use default empty list
                    newEvents = new ArrayList<>();

                    // client-side message; value dependent on status
                    String clientMsg = "";

                    if (!isEventsResponseOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_bad_req");
                    }
                    else if (!isEventsBodyOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_body");
                    }

                    // create error message
                    String unknownServerMsg = sMsgs.get("toast_user_response_unknown");
                    String serverMsg = (isEventsMsgOK(res)) ? res.body().msg : unknownServerMsg;
                    newMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventListCallback.onGetAllError(newEvents, newMsg);
                }
            }

            @Override
            public void onFailure (@NonNull Call<EventsResponse> call, @NonNull Throwable t) {
                // use default empty list
                List<Event> newEvents = new ArrayList<>();

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                String newMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventListCallback.onGetAllError(newEvents, newMsg);
            }
        });
    }

    //public Event getEvent (@NonNull String remoteId, @NonNull EventResponseCallback eventCallback)
    public void getEvent (@NonNull String remoteId, @NonNull EventResponseCallback eventCallback) {
        // set API function handle
        Call<EventResponse> call = mEventApi.getUserEvent(remoteId);

        // create a background thread
        call.enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse (
                    @NonNull Call<EventResponse> call, @NonNull Response<EventResponse> res)
            {
                boolean isAllOK =
                        isEventBodyOK(res) && isEventResponseOK(res) && isEventMsgOK(res);

                Event newEvent;
                String newMsg;

                if (isAllOK) {
                    newEvent = createDomainEventFromResponse(res.body().event);
                    newMsg = res.body().msg;

                    // notify client of successful get operation
                    eventCallback.onGetSuccess(newEvent, newMsg);
                }

                else {
                    // use default event
                    newEvent = Event.createDefault();
                    newEvent.remoteId = remoteId;

                    // client-side message; value dependent on status
                    String clientMsg = "";

                    if (!isEventResponseOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_bad_req");
                    }
                    else if (!isEventBodyOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_body");
                    }

                    // create error message
                    String unknownServerMsg = sMsgs.get("toast_user_response_unknown");
                    String serverMsg = (isEventMsgOK(res)) ? res.body().msg : unknownServerMsg;
                    newMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventCallback.onGetError(newEvent, newMsg);
                }
            }

            @Override
            public void onFailure (@NonNull Call<EventResponse> call, @NonNull Throwable t) {
                // use default event
                Event newEvent = Event.createDefault();
                newEvent.remoteId = remoteId;

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                String newMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventCallback.onGetError(newEvent, newMsg);
            }
        });
    }

    //public Event updateEvent (
    public void updateEvent (
            @NonNull String remoteId,
            @NonNull Event event,
            @NonNull EventResponseCallback eventCallback)
    {
        // create the PUT request object
        UpdateEventRequest updateRequest =
                new UpdateEventRequest(
                        event.title, event.location, event.datetime, event.description);

        // set API function handle
        Call<EventResponse> call = mEventApi.updateUserEvent(remoteId, updateRequest);

        // create a background thread
        call.enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse (
                    @NonNull Call<EventResponse> call, @NonNull Response<EventResponse> res)
            {
                boolean isAllOK =
                        isEventResponseOK(res) && isEventOK(res) && isEventMsgOK(res);

                Event newEvent;
                String newMsg;

                // TODO: event does not currently have a local id so set to 0
                //       this will change when the local db storage is reimplemented
                if (isAllOK) {
                    newEvent = createDomainEventFromResponse(res.body().event);
                    newMsg = res.body().msg;

                    // notify client of successful Event update
                    eventCallback.onUpdateSuccess(newEvent, newMsg);
                }
                else {
                    // use request event
                    newEvent = Event.createDefault();
                    newEvent.copyFrom(event);
                    newEvent.remoteId = remoteId;

                    // client-side message; value dependent on status
                    String clientMsg = "";

                    if (!isEventResponseOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_bad_req");
                    }
                    else if (!isEventBodyOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_body");
                    }
                    else if (!isEventOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_event");
                    }

                    // create error message
                    String unknownServerMsg = sMsgs.get("toast_user_response_unknown");
                    String serverMsg = (isEventMsgOK(res)) ? res.body().msg : unknownServerMsg;
                    newMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventCallback.onUpdateError(newEvent, newMsg);
                }
            }

            @Override
            public void onFailure (@NonNull Call<EventResponse> call, @NonNull Throwable t) {
                // use request event
                Event newEvent = Event.createDefault();
                newEvent.copyFrom(event);
                newEvent.remoteId = remoteId;

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                String newMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventCallback.onUpdateError(newEvent, newMsg);
            }
        });
    }

    //public String deleteEvent (
    public void deleteEvent (
            @NonNull String remoteId, @NonNull EventListResponseCallback eventListCallback)
    {
        // set API function handle
        Call<DeleteEventResponse> call = mEventApi.deleteUserEvent(remoteId);

        // create a background thread
        call.enqueue(new Callback<DeleteEventResponse>() {
            @Override
            public void onResponse (
                    @NonNull Call<DeleteEventResponse> call, @NonNull Response<DeleteEventResponse> res)
            {
                boolean isAllOK =
                        isDeleteEventResponseOK(res)
                                && isDeleteEventOK(res)
                                && isDeleteEventMsgOK(res);

                String newId;
                String newMsg;

                // TODO: event does not currently have a local id so set to 0
                //       this will change when the local db storage is reimplemented
                if (isAllOK) {
                    newId = res.body().id;
                    newMsg = res.body().msg;

                    // notify client of successful Event deletion
                    eventListCallback.onDeleteSuccess(newId, newMsg);
                }
                else {
                    // client-side message; value dependent on status
                    String clientMsg = "";

                    if (!isDeleteEventResponseOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_bad_req");
                    }
                    else if (!isDeleteEventBodyOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_body");
                    }
                    else if (!isDeleteEventOK(res)) {
                        clientMsg = sMsgs.get("toast_user_response_no_event");
                    }

                    // create error message
                    String unknownServerMsg = sMsgs.get("toast_user_response_unknown");
                    String serverMsg = (isDeleteEventMsgOK(res)) ? res.body().msg : unknownServerMsg;
                    newMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventListCallback.onDeleteError(newMsg);
                }
            }

            @Override
            public void onFailure (@NonNull Call<DeleteEventResponse> call, @NonNull Throwable t) {
                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                String newMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventListCallback.onDeleteError(newMsg);
            }
        });
    }

    // createDomainEventsFromResponse: convert incoming event list response into domain events list
    private List<Event> createDomainEventsFromResponse (@NonNull List<NetEvent> responseEvents) {
        List<Event> outputList = new ArrayList<>(responseEvents.size());

        for (NetEvent responseEvent : responseEvents) {
            outputList.add(createDomainEventFromResponse(responseEvent));
        }

        return outputList;
    }

    /**
     * updateDomainEventsFromResponse:
     * targets domain event list for updating by resetting the list with the updated one
     */
    /*
    private void updateDomainEventsFromResponse (
            @NonNull List<Event> domainEvents, @NonNull List<NetEvent> responseEvents)
    {
        List<Event> eventsToUpdate = createEventUpdateListFromResponse(domainEvents, responseEvents);

        domainEvents.clear();
        domainEvents.addAll(eventsToUpdate);
    }
    */

    /**
     * createEventUpdateListFromResponse:
     * creates an updated list of domain event objects from the server response
     * the only differences are those newly added or changed from the client.
     * the original object references are still intact
     */
    /*
    private List<Event> createEventUpdateListFromResponse (
            @NonNull List<Event> domainEvents, @NonNull List<NetEvent> responseEvents)
    {
        Map<String, Event> domainEventMap = mapListEvents(domainEvents);
        List<Event> eventsToUpdate = new ArrayList<>(responseEvents.size());

        // for each existing domainEvent,
        //   update domainEvent from responseEvent,
        //   otherwise set null domainEvent to responseEvent
        for (NetEvent responseEvent : responseEvents) {
            Event domainEvent = domainEventMap.get(responseEvent.id);
            Event eventFromResponse = createDomainEventFromResponse(responseEvent);

            if (domainEvent != null) {
                domainEvent.copyFrom(eventFromResponse);
            }
            else {
                domainEvent = eventFromResponse;
            }

            eventsToUpdate.add(domainEvent);
        }

        return eventsToUpdate;
    }
    */

    /*
    // mapListEvents: creates domain event objects from network response events
    private Map<String, Event> mapListEvents(@NonNull List<Event> domainEvents) {
        Map<String, Event> outputMap = new HashMap<>(domainEvents.size());

        for (Event domainEvent : domainEvents) {
            outputMap.put(domainEvent.remoteId, domainEvent);
        }

        return outputMap;
    }
    */

    // createDomainEventFromResponse: creates domain event object from network response event
    private Event createDomainEventFromResponse (@NonNull NetEvent responseEvent) {
        // local id is unknown to remote, so setting to zero
        // remote id is set to the response event id
        return Event.create(
                0,
                responseEvent.id,
                responseEvent.title,
                responseEvent.location,
                responseEvent.datetime,
                responseEvent.description
        );
    }

    // response validation helpers: isResponseOK, isBodyOK, isTokenOK, isUserOK, isMsgOK
    private boolean isEventResponseOK (Response<EventResponse> res) {
        return res.isSuccessful();
    }

    private boolean isEventsResponseOK (Response<EventsResponse> res) {
        return res.isSuccessful();
    }

    private boolean isDeleteEventResponseOK(Response<DeleteEventResponse> res) {
        return res.isSuccessful();
    }

    private boolean isEventBodyOK (Response<EventResponse> res) {
        return res.body() != null;
    }

    private boolean isEventsBodyOK (Response<EventsResponse> res) {
        return res.body() != null;
    }

    private boolean isDeleteEventBodyOK(Response<DeleteEventResponse> res) {
        return res.body() != null;
    }

    private boolean isEventMsgOK (Response<EventResponse> res) {
        return (res.body() != null) && (res.body().msg != null);
    }

    private boolean isEventsMsgOK (Response<EventsResponse> res) {
        return (res.body() != null) && (res.body().msg != null);
    }

    private boolean isDeleteEventMsgOK(Response<DeleteEventResponse> res) {
        return (res.body() != null) && (res.body().msg != null);
    }

    private boolean isEventOK (Response<EventResponse> res) {
        return (res.body() != null) && (res.body().event != null);
    }

    private boolean isEventsOK (Response<EventsResponse> res) {
        return (res.body() != null) && (res.body().events != null);
    }

    private boolean isDeleteEventOK(Response<DeleteEventResponse> res) {
        return (res.body() != null) && (res.body().id != null) && !res.body().id.isEmpty();
    }
}
