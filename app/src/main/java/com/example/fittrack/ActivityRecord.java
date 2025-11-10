package com.example.fittrack;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "activity_records")
public class ActivityRecord {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public double distance;
    public double calories;
    public long duration;
    public String date;

    // Default constructor for Room
    public ActivityRecord() {}

    // Getters
    public int getId() { return id; }
    public double getDistance() { return distance; }
    public double getCalories() { return calories; }
    public long getDuration() { return duration; }
    public String getDate() { return date; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setDistance(double distance) { this.distance = distance; }
    public void setCalories(double calories) { this.calories = calories; }
    public void setDuration(long duration) { this.duration = duration; }
    public void setDate(String date) { this.date = date; }
}