package com.example.fittrack;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {ActivityRecord.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ActivityDao activityDao();

    // Add migration from version 1 to 2
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Since we're just starting, we can recreate the table
            // Or add any new columns if needed
        }
    };
}