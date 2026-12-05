package com.zybooks.eventtracker.networkmodel;

import com.squareup.moshi.Json;

// NetEvent: the API response Event object
public class NetEvent {
    // converts server _id to id
    // TODO: set this from server side if using multiple clients
    @Json(name = "_id")
    public String id;  // the primary id (a.k.a. remoteId on client)
    //public String ownerId;
    public String title;
    public String location;
    public long datetime;
    public String description;
}
