package com.example.libertiesevents;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertiesevents.model.Event;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class EventsActivity extends AppCompatActivity {

    public static final int REQUEST_CODE_SINGLE_LOCATION = 2;

    public static final String[] PERMISSIONS = new String[]{
            Manifest.permission.ACCESS_FINE_LOCATION
    };

    private ArrayList<Event> events = new ArrayList<>();
    private ArrayList<Event> shownEvents = new ArrayList<>();
    private LocationManager locationManager;
    private LocationListener locationListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_events);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("events");
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                events.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Event event = snapshot.getValue(Event.class);
                    events.add(event);
                }
                showEvents(events);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });

        ListView listView = findViewById(R.id.eventList);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View itemView, int position, long id) {
                Intent intent = new Intent(EventsActivity.this, EventDetailActivity.class);
                intent.putExtra("event_id", shownEvents.get(position).event_id);
                startActivity(intent);
            }
        });

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                showEventsNearMe(location);
            }
        };
    }

    private void showEvents(ArrayList<Event> eventsToShow) {
        shownEvents = eventsToShow;
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < eventsToShow.size(); i++) {
            Event event = eventsToShow.get(i);
            names.add(event.title + " - " + formatDate(event.datetime.start));
        }

        ListView listView = findViewById(R.id.eventList);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        listView.setAdapter(adapter);
    }

    private String formatDate(String start) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
            input.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = input.parse(start);
            return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date);
        } catch (Exception e) {
            return start;
        }
    }

    public void onNearMeClick(View view) {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestSingleUpdate(
                    LocationManager.GPS_PROVIDER,
                    locationListener,
                    Looper.myLooper()
            );
        } else {
            ActivityCompat.requestPermissions(this, PERMISSIONS, REQUEST_CODE_SINGLE_LOCATION);
        }
    }

    private void showEventsNearMe(Location location) {
        ArrayList<Event> nearby = new ArrayList<>();
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            float[] distance = new float[1];
            Location.distanceBetween(location.getLatitude(), location.getLongitude(),
                    event.location.coordinates.lat, event.location.coordinates.lng, distance);
            if (distance[0] <= 2000) {
                nearby.add(event);
            }
        }

        showEvents(nearby);
        Toast.makeText(this, nearby.size() + " events within 2 km", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_SINGLE_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                onNearMeClick(findViewById(R.id.buttonNearMe));
            }
        }
    }
}
