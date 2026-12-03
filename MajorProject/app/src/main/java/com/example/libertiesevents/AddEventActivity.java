package com.example.libertiesevents;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertiesevents.model.Coordinates;
import com.example.libertiesevents.model.Event;
import com.example.libertiesevents.model.EventDateTime;
import com.example.libertiesevents.model.EventLocation;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AddEventActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_event);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void onSaveClick(View view) {
        EditText editTitle = findViewById(R.id.editTitle);
        EditText editDescription = findViewById(R.id.editDescription);
        EditText editDate = findViewById(R.id.editDate);
        EditText editTime = findViewById(R.id.editTime);
        EditText editVenue = findViewById(R.id.editVenue);
        EditText editLatitude = findViewById(R.id.editLatitude);
        EditText editLongitude = findViewById(R.id.editLongitude);

        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String time = editTime.getText().toString().trim();
        String venue = editVenue.getText().toString().trim();
        String latitude = editLatitude.getText().toString().trim();
        String longitude = editLongitude.getText().toString().trim();

        boolean valid = true;

        if (title.isEmpty()) {
            editTitle.setError("Please enter a title");
            valid = false;
        }

        if (description.isEmpty()) {
            editDescription.setError("Please enter a description");
            valid = false;
        }

        String start = toStartTime(date, time);
        if (start == null) {
            editDate.setError("Please enter the date as dd/mm/yyyy");
            editTime.setError("Please enter the time as hh:mm");
            valid = false;
        }

        if (venue.isEmpty()) {
            editVenue.setError("Please enter a venue");
            valid = false;
        }

        if (!isNumber(latitude)) {
            editLatitude.setError("Please enter a latitude");
            valid = false;
        }

        if (!isNumber(longitude)) {
            editLongitude.setError("Please enter a longitude");
            valid = false;
        }

        if (valid) {
            Coordinates coordinates = new Coordinates();
            coordinates.lat = Double.parseDouble(latitude);
            coordinates.lng = Double.parseDouble(longitude);

            EventLocation location = new EventLocation();
            location.venue_name = venue;
            location.coordinates = coordinates;

            EventDateTime datetime = new EventDateTime();
            datetime.start = start;

            Event event = new Event();
            event.title = title;
            event.description = description;
            event.datetime = datetime;
            event.location = location;

            DatabaseReference eventsRef = FirebaseDatabase.getInstance().getReference("events");
            String eventId = eventsRef.push().getKey();
            event.event_id = eventId;
            eventsRef.child(eventId).setValue(event);

            Toast.makeText(this, "Event added", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private boolean isNumber(String text) {
        try {
            Double.parseDouble(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String toStartTime(String date, String time) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            input.setLenient(false);
            Date start = input.parse(date + " " + time);
            SimpleDateFormat output = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
            output.setTimeZone(TimeZone.getTimeZone("UTC"));
            return output.format(start);
        } catch (Exception e) {
            return null;
        }
    }
}
