package com.zybooks.eventtracker.apiservice;

import com.zybooks.eventtracker.networkmodel.CreateEventRequest;
import com.zybooks.eventtracker.networkmodel.UpdateEventRequest;
import com.zybooks.eventtracker.networkmodel.EventResponse;
import com.zybooks.eventtracker.networkmodel.EventsResponse;
import com.zybooks.eventtracker.networkmodel.DeleteEventResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

// TODO: there should be data models for create, update, get, getAll, delete;
//       there should also be data model for event response
public interface EventApi {
    // GET /events
    // returns a response containing a list of Events
    @GET(".")
    Call<EventsResponse> getUserEvents();

    // POST /events
    // returns a newly created and stored Event
    @POST(".")
    Call<EventResponse> createUserEvent (@Body CreateEventRequest request);

    // GET /events/{id}
    // returns a single event
    @GET("{id}")
    Call<EventResponse> getUserEvent (@Path("id") String id);

    // PUT /events/{id}
    // returns an updated event
    @PUT("{id}")
    Call<EventResponse> updateUserEvent (@Path("id") String id, @Body UpdateEventRequest request);

    // DELETE /events/{id}
    // returns an id for the deleted event
    @DELETE("{id}")
    Call<DeleteEventResponse> deleteUserEvent (@Path("id") String id);

    // GET /events/search?fields[]=title&fields[]=location&fields[]=description&startDate=x&endDate=y
    // returns a list of events given a search term filtered for certain database fields
    @GET("/search")
    Call<EventsResponse> searchUserEvents (
            @Query("fields[]") List<String> fields,
            @Query("searchTerm") String searchTerm,
            @Query("startDate") long startDate,
            @Query("endDate") long endDate);
}
