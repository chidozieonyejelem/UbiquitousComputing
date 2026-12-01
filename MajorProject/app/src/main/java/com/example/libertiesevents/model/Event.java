package com.example.libertiesevents.model;

import com.google.firebase.database.IgnoreExtraProperties;

import java.util.List;

@IgnoreExtraProperties
public class Event {
    public String event_id;
    public String title;
    public String description;
    public String category;
    public PartnerOrganisation partner_organization;
    public EventDateTime datetime;
    public EventLocation location;
    public int capacity;
    public boolean is_free;
    public List<String> accessibility;

    public Event()
    {
    }
}
