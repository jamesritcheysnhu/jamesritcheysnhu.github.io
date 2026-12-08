package com.zybooks.eventtracker.clientmodel;

import androidx.annotation.NonNull;

import java.time.Instant;

// TODO: this model is to be used in place of dbmodel.Event temporarily
// TODO: remote ids are null unless a connection can be made and syncs
// TODO/NOTE: owner id is unnecessary on client with no admin feature

public class Event {
    // id: the local (offline) secondary id
    public int id;

    // remoteId: the primary remote database identifier
    public String remoteId;

    // ownerId: the id of the user that owns this event
    //public String ownerId;

    // title: the event's title
    @NonNull
    public String title;

    // location: the event's location
    public String location;

    // datetime: Unix timestamp
    public long datetime;

    // description: the event's description
    public String description;

    private Event (
            int id, String remoteId,
            @NonNull String title, String location,
            long datetime, String description)
    {
        this.id = id;
        this.remoteId = remoteId;
        //this.ownerId = ownerId;
        this.title = title;
        this.location = location;
        this.datetime = datetime;
        this.description = description;
    }

    private Event () {
        this(
                0, "",
                "", "",
                Instant.now().toEpochMilli(),"");
    }

    // create: returns a fully constructed event
    public static Event create (
            int id, String remoteId,
            @NonNull String title, String location,
            long datetime, String description)
    {
        return new Event(id, remoteId, title, location, datetime, description);
    }

    // createDefault: returns an empty Event
    public static Event createDefault () {
        return new Event();
    }

    public void copyFrom (@NonNull Event sourceEvent) {
        this.id = sourceEvent.id;
        this.remoteId = sourceEvent.remoteId;
        //this.ownerId = sourceEvent.ownerId;
        this.title = sourceEvent.title;
        this.location = sourceEvent.location;
        this.datetime = sourceEvent.datetime;
        this.description = sourceEvent.description;
    }

    public boolean hasSameId (Event sourceEvent) {
        return this.remoteId.equals(sourceEvent.remoteId);
    }

    public boolean equals (Event sourceEvent) {
        return
                this.id == sourceEvent.id &&
                this.remoteId.equals(sourceEvent.remoteId) &&
                this.title.equals(sourceEvent.title) &&
                this.location.equals(sourceEvent.location) &&
                this.datetime == sourceEvent.datetime &&
                this.description.equals(sourceEvent.description);
    }
}