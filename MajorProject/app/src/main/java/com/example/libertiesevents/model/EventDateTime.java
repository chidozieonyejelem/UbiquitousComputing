package com.example.libertiesevents.model;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class EventDateTime {
    public String start;
    public String end;
    public String recurrence;

    public EventDateTime()
    {
    }
}
