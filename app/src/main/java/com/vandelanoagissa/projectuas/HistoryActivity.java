package com.vandelanoagissa.projectuas;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Iterator;

public class HistoryActivity extends AppCompatActivity {

    DatabaseHelper db;
    SQLiteDatabase database;
    ArrayList<Transaction> history = new ArrayList<>();
    HistoryAdapter adapter;
    ImageView btnDelete, btnBack;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = new DatabaseHelper(this);
        database = db.getWritableDatabase();

        btnBack = findViewById(R.id.btnBack);
        btnDelete = findViewById(R.id.btnDelete);
        RecyclerView rv = findViewById(R.id.rvHistory);

        rv.setLayoutManager(new LinearLayoutManager(this));
        
        loadHistory();

        adapter = new HistoryAdapter(history, () -> {
            // Callback when long pressed
            btnDelete.setVisibility(View.VISIBLE);
        });
        rv.setAdapter(adapter);

        btnBack.setOnClickListener(v -> {
            if (adapter.isSelectionMode()) {
                cancelSelection();
            } else {
                finish();
            }
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete History")
                    .setMessage("Are you sure you want to delete the selected history?")
                    .setPositiveButton("Delete", (dialog, which) -> deleteSelected())
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Handle hardware back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (adapter.isSelectionMode()) {
                    cancelSelection();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void loadHistory() {
        history.clear();
        Cursor c = database.rawQuery("SELECT id, type, amount FROM history ORDER BY id DESC", null);
        while (c.moveToNext()) {
            history.add(new Transaction(
                    c.getInt(0),
                    c.getString(1),
                    c.getInt(2)
            ));
        }
        c.close();
    }

    private void deleteSelected() {
        Iterator<Transaction> iterator = history.iterator();
        while (iterator.hasNext()) {
            Transaction t = iterator.next();
            if (t.isSelected) {
                database.delete("history", "id = ?", new String[]{String.valueOf(t.id)});
                iterator.remove();
            }
        }
        cancelSelection();
    }

    private void cancelSelection() {
        adapter.setSelectionMode(false);
        btnDelete.setVisibility(View.GONE);
    }
}
