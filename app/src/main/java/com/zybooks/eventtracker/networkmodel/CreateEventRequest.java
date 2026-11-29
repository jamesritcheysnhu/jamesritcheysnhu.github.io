package com.zybooks.eventtracker.networkmodel;

public class CreateEventRequest {
    public String title;
    public String location;
    public long datetime;
    public String description;

    public CreateEventRequest (String title, String location, long datetime, String description) {
        this.title = title;
        this.location = location;
        this.datetime = datetime;
        this.description = description;
    }
}
