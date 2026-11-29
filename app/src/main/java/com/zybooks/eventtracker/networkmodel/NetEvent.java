package com.zybooks.eventtracker.networkmodel;

// NetEvent: the API response Event object
public class NetEvent {
    public String id;  // the primary id (a.k.a. remoteId on client)
    //public String ownerId;
    public String title;
    public String location;
    public long datetime;
    public String description;
}
