package com.example.libertiesevents.model;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class EventLocation {
    public String venue_name;
    public String address;
    public String eircode;
    public String area;
    public Coordinates coordinates;

    public EventLocation()
    {
    }
}
