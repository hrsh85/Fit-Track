package com.example.fittrack; // keep your actual package here

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.room.Room;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.*;

import java.util.Date;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_LOCATION = 1001;

    FusedLocationProviderClient fusedLocationClient;
    Location lastLocation;
    double totalDistance = 0.0; // in km
    boolean isTracking = false;
    long startTime = 0L;

    TextView tvDistance, tvSpeed, tvCalories, tvTime;
    Button btnStart, btnStop, btnHistory;

    AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Views
        tvDistance = findViewById(R.id.tvDistance);
        tvSpeed = findViewById(R.id.tvSpeed);
        tvCalories = findViewById(R.id.tvCalories);
        tvTime = findViewById(R.id.tvTime);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);
        btnHistory = findViewById(R.id.btnHistory);

        // Room DB (quick prototype: allow main thread queries)
        db = Room.databaseBuilder(getApplicationContext(),
                        AppDatabase.class, "fittrack-db")
                .allowMainThreadQueries()
                .fallbackToDestructiveMigration() // This will recreate DB if schema changes
                .build();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnStart.setOnClickListener(v -> startTracking());
        btnStop.setOnClickListener(v -> stopTracking());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
    }

    private void startTracking() {
        // Request runtime permission if needed
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
            return;
        }

        totalDistance = 0.0;
        lastLocation = null;
        isTracking = true;
        startTime = System.currentTimeMillis();

        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 2000).build();

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        Toast.makeText(this, "Tracking started", Toast.LENGTH_SHORT).show();
    }

    private void stopTracking() {
        if (!isTracking) {
            Toast.makeText(this, "Not tracking right now", Toast.LENGTH_SHORT).show();
            return;
        }
        isTracking = false;
        fusedLocationClient.removeLocationUpdates(locationCallback);
        long durationSec = (System.currentTimeMillis() - startTime) / 1000;
        double calories = calculateCalories(totalDistance, 70); // default weight 70kg

        // Save to DB
        ActivityRecord record = new ActivityRecord();
        record.distance = totalDistance;
        record.calories = calories;
        record.duration = durationSec;
        record.date = new Date().toString();

        db.activityDao().insert(record);

        Toast.makeText(this, "Tracking stopped. Saved session.", Toast.LENGTH_SHORT).show();
    }

    private double calculateCalories(double distanceKm, double weightKg) {
        // Simple estimate: calories = distance (km) * weight (kg) * factor
        return distanceKm * weightKg * 1.036;
    }

    LocationCallback locationCallback = new LocationCallback() {
        @Override
        public void onLocationResult(@NonNull LocationResult locationResult) {
            if (!isTracking) return;
            for (Location loc : locationResult.getLocations()) {
                if (lastLocation != null) {
                    double distMeters = lastLocation.distanceTo(loc);
                    double distKm = distMeters / 1000.0;
                    totalDistance += distKm;

                    long timeElapsedSec = (System.currentTimeMillis() - startTime) / 1000;
                    double speedKph = (timeElapsedSec > 0) ? (totalDistance / (timeElapsedSec / 3600.0)) : 0.0;
                    double calories = calculateCalories(totalDistance, 70);

                    tvDistance.setText(String.format("Distance: %.2f km", totalDistance));
                    tvSpeed.setText(String.format("Speed: %.2f km/h", speedKph));
                    tvCalories.setText(String.format("Calories: %.1f", calories));
                    tvTime.setText("Time: " + timeElapsedSec + " s");
                }
                lastLocation = loc;
            }
        }
    };

    // Handle result of runtime permission dialog
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startTracking();
            } else {
                Toast.makeText(this, "Location permission needed to track", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // cleanup
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }
}
