package com.example.fittrack;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ActivityDao {
    @Insert
    void insert(ActivityRecord record);

    @Query("SELECT * FROM activity_records ORDER BY id DESC")
    List<ActivityRecord> getAll();

    @Query("DELETE FROM activity_records")
    void deleteAll();
}