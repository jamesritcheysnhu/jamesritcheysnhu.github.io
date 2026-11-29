package com.zybooks.eventtracker.apiservice;

import androidx.annotation.NonNull;

import com.zybooks.eventtracker.clientmodel.Event;
import com.zybooks.eventtracker.networkmodel.CreateEventRequest;
import com.zybooks.eventtracker.networkmodel.DeleteEventResponse;
import com.zybooks.eventtracker.networkmodel.EventResponse;
import com.zybooks.eventtracker.networkmodel.EventsResponse;
import com.zybooks.eventtracker.networkmodel.NetEvent;
import com.zybooks.eventtracker.networkmodel.UpdateEventRequest;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.OkHttpClient;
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

    // mEvents: the event list
    private List<Event> mEvents;

    // mEvent: an Event used for response callbacks
    private Event mEvent;

    // mRemoteId: a remote id used for response callbacks
    private String mRemoteId;

    public RemoteEventRepository(@NonNull EncryptedJWTStore encryptedJWTStore) {
        super(encryptedJWTStore);

        // TODO: base url routes to localhost in dev, switch to network url in production
        // listen on localhost on port 3000
        // interceptors:
        // https://www.makrosites.com/android-development/retrofit-rest-api-jwt-android/
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(encryptedJWTStore))
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:3000/events/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build();

        // create API
        mEventApi = retrofit.create(EventApi.class);

        // create default event list
        mEvents = new ArrayList<Event>();

        // create default event
        mEvent = Event.createDefault();
    }

    // TODO: EventListViewModel and EventViewModel both define their own callbacks
    public Event createEvent (@NonNull Event event, @NonNull EventResponseCallback eventCallback)
            throws IOException, GeneralSecurityException
    {
        // create the POST request object
        CreateEventRequest createRequest =
                new CreateEventRequest(
                        event.title, event.location, event.datetime, event.description);

        // set API function handle
        Call<EventResponse> call = mEventApi.createUserEvent(createRequest);

        // create a background thread
        call.enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<EventResponse> call, @NonNull Response<EventResponse> res)
            {
                boolean isAllOK =
                        isEventResponseOK(res) && isEventOK(res) && isEventMsgOK(res);

                // TODO: event does not currently have a local id so set to 0
                //       this will change when the local db storage is reimplemented
                if (isAllOK) {
                    mEvent = createDomainEventFromResponse(res.body().event);
                    mMsg = res.body().msg;

                    // notify client of successful Event creation
                    eventCallback.onCreateSuccess(mEvent, mMsg);
                }
                else {
                    // use request event
                    mEvent = Event.createDefault();
                    mEvent.copyFrom(event);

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
                    mMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventCallback.onCreateError(mEvent, mMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<EventResponse> call, @NonNull Throwable t) {
                // use request event
                mEvent = Event.createDefault();
                mEvent.copyFrom(event);

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                mMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventCallback.onCreateError(mEvent, mMsg);
            }
        });

        return mEvent;
    }

    public List<Event> getEvents (@NonNull EventResponseCallback eventCallback)
            throws IOException, GeneralSecurityException
    {
        // set API function handle
        Call<EventsResponse> call = mEventApi.getUserEvents();

        // create a background thread
        call.enqueue(new Callback<EventsResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<EventsResponse> call, @NonNull Response<EventsResponse> res)
            {
                boolean isAllOK =
                        isEventsBodyOK(res)
                                && isEventsOK(res)
                                && isEventsResponseOK(res)
                                && isEventsMsgOK(res);

                if (isAllOK) {
                    mEvents = createDomainEventsFromResponse(res.body().events);
                    mMsg = res.body().msg;

                    // notify client of successful get operation
                    eventCallback.onGetAllSuccess(mEvents, mMsg);
                }

                else {
                    // use default empty list
                    mEvents = new ArrayList<>();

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
                    mMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventCallback.onGetAllError(mEvents, mMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<EventsResponse> call, @NonNull Throwable t) {
                // use default empty list
                mEvents = new ArrayList<>();

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                mMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventCallback.onGetAllError(mEvents, mMsg);
            }
        });

        return mEvents;
    }

    public Event getEvent (@NonNull String remoteId, @NonNull EventResponseCallback eventCallback)
            throws IOException, GeneralSecurityException
    {
        // set API function handle
        Call<EventResponse> call = mEventApi.getUserEvent(remoteId);

        // create a background thread
        call.enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<EventResponse> call, @NonNull Response<EventResponse> res)
            {
                boolean isAllOK =
                        isEventBodyOK(res) && isEventResponseOK(res) && isEventMsgOK(res);

                if (isAllOK) {
                    mEvent = createDomainEventFromResponse(res.body().event);
                    mMsg = res.body().msg;

                    // notify client of successful get operation
                    eventCallback.onGetSuccess(mEvent, mMsg);
                }

                else {
                    // use default event
                    mEvent = Event.createDefault();
                    mEvent.remoteId = remoteId;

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
                    mMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventCallback.onGetError(mEvent, mMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<EventResponse> call, @NonNull Throwable t) {
                // use default event
                mEvent = Event.createDefault();
                mEvent.remoteId = remoteId;

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                mMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventCallback.onGetError(mEvent, mMsg);
            }
        });

        return mEvent;
    }

    public Event updateEvent (
            @NonNull String remoteId,
            @NonNull Event event,
            @NonNull EventResponseCallback eventCallback)
            throws IOException, GeneralSecurityException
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
            public void onResponse(
                    @NonNull Call<EventResponse> call, @NonNull Response<EventResponse> res)
            {
                boolean isAllOK =
                        isEventResponseOK(res) && isEventOK(res) && isEventMsgOK(res);

                // TODO: event does not currently have a local id so set to 0
                //       this will change when the local db storage is reimplemented
                if (isAllOK) {
                    mEvent = createDomainEventFromResponse(res.body().event);
                    mMsg = res.body().msg;

                    // notify client of successful Event update
                    eventCallback.onUpdateSuccess(mEvent, mMsg);
                }
                else {
                    // use request event
                    mEvent = Event.createDefault();
                    mEvent.copyFrom(event);
                    mEvent.remoteId = remoteId;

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
                    mMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventCallback.onUpdateError(mEvent, mMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<EventResponse> call, @NonNull Throwable t) {
                // use request event
                mEvent = Event.createDefault();
                mEvent.copyFrom(event);
                mEvent.remoteId = remoteId;

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                mMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventCallback.onUpdateError(mEvent, mMsg);
            }
        });

        return mEvent;
    }

    public String deleteEvent (
            @NonNull String remoteId, @NonNull EventResponseCallback eventCallback)
            throws IOException, GeneralSecurityException
    {
        // set API function handle
        Call<DeleteEventResponse> call = mEventApi.deleteUserEvent(remoteId);

        // create a background thread
        call.enqueue(new Callback<DeleteEventResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<DeleteEventResponse> call, @NonNull Response<DeleteEventResponse> res)
            {
                boolean isAllOK =
                        isDeleteEventResponseOK(res)
                                && isDeleteEventOK(res)
                                && isDeleteEventMsgOK(res);

                // always set id for success or fail
                mRemoteId = remoteId;

                // TODO: event does not currently have a local id so set to 0
                //       this will change when the local db storage is reimplemented
                if (isAllOK) {
                    mMsg = res.body().msg;

                    // notify client of successful Event deletion
                    eventCallback.onDeleteSuccess(mRemoteId, mMsg);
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
                    mMsg = buildErrorMessage(clientMsg, serverMsg);

                    // notify client of (no) changes
                    eventCallback.onDeleteError(mRemoteId, mMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<DeleteEventResponse> call, @NonNull Throwable t) {
                // always set remoteId for success or fail
                mRemoteId = remoteId;

                // create error message
                String serverMsg = sMsgs.get("toast_user_response_unknown");
                String clientMsg = sMsgs.get("toast_user_response_bad_net");
                mMsg = buildErrorMessage(clientMsg, serverMsg);

                // notify client of error
                eventCallback.onDeleteError(mRemoteId, mMsg);
            }
        });

        return mRemoteId;
    }

    // createDomainEventsFromResponse: convert incoming event list response into domain events list
    private List<Event> createDomainEventsFromResponse(@NonNull List<NetEvent> responseEvents) {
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
    private void updateDomainEventsFromResponse (
            @NonNull List<Event> domainEvents, @NonNull List<NetEvent> responseEvents)
    {
        List<Event> eventsToUpdate = createEventUpdateListFromResponse(domainEvents, responseEvents);

        domainEvents.clear();
        domainEvents.addAll(eventsToUpdate);
    }

    /**
     * createEventUpdateListFromResponse:
     * creates an updated list of domain event objects from the server response
     * the only differences are those newly added or changed from the client.
     * the original object references are still intact
     */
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

    // mapListEvents: creates domain event objects from network response events
    private Map<String, Event> mapListEvents(@NonNull List<Event> domainEvents) {
        Map<String, Event> outputMap = new HashMap<>(domainEvents.size());

        for (Event domainEvent : domainEvents) {
            outputMap.put(domainEvent.remoteId, domainEvent);
        }

        return outputMap;
    }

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
        return (res.body() != null) && (res.body().msg != null) && !res.body().msg.isEmpty();
    }

    private boolean isEventsMsgOK (Response<EventsResponse> res) {
        return (res.body() != null) && (res.body().msg != null) && !res.body().msg.isEmpty();
    }

    private boolean isDeleteEventMsgOK(Response<DeleteEventResponse> res) {
        return (res.body() != null) && (res.body().msg != null) && !res.body().msg.isEmpty();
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
