package com.example.libertiesevents.model;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class Event {
    public String event_id;
    public String title;
    public String description;
    public EventDateTime datetime;
    public EventLocation location;

    public Event()
    {
    }
}
