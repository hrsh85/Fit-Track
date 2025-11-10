package com.example.fittrack;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private MaterialButton btnClear;
    private AppDatabase db;
    private HistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnClear = findViewById(R.id.btnClear);

        db = Room.databaseBuilder(getApplicationContext(),
                        AppDatabase.class, "fittrack-db")
                .allowMainThreadQueries()
                .fallbackToDestructiveMigration() // This will recreate DB if schema changes
                .build();

        setupRecyclerView();
        btnClear.setOnClickListener(v -> clearHistory());
    }

    private void setupRecyclerView() {
        List<ActivityRecord> records = db.activityDao().getAll();

        if (records.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            adapter = new HistoryAdapter(records);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);
        }
    }

    private void clearHistory() {
        db.activityDao().deleteAll();
        setupRecyclerView();
    }
}