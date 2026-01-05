package com.vandelanoagissa.projectuas;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    DatabaseHelper db;
    SQLiteDatabase database;
    ArrayList<Transaction> history = new ArrayList<>();
    HistoryAdapter adapter;
    ExtendedFloatingActionButton btnFilter;
    String currentFilterDate = null;

    private void hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().getInsetsController().hide(WindowInsets.Type.navigationBars());
        } else {
            // For older APIs
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        hideSystemUI();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        database = db.getWritableDatabase();

        btnFilter = findViewById(R.id.btnFilter);
        RecyclerView rv = findViewById(R.id.rvHistory);

        rv.setLayoutManager(new LinearLayoutManager(this));
        
        loadHistory(null);

        adapter = new HistoryAdapter(history, () -> {
            // Show delete button in toolbar
            invalidateOptionsMenu(); 
            btnFilter.hide();
        });
        rv.setAdapter(adapter);

        btnFilter.setOnClickListener(v -> showDatePicker());
        
        // Long click to reset filter
        btnFilter.setOnLongClickListener(v -> {
            if (currentFilterDate != null) {
                currentFilterDate = null;
                loadHistory(null);
                adapter.notifyDataSetChanged();
                btnFilter.setText("Filter");
                Toast.makeText(this, "Filter cleared", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.history_menu, menu);
        MenuItem deleteItem = menu.findItem(R.id.action_delete);
        deleteItem.setVisible(adapter.isSelectionMode());
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            new AlertDialog.Builder(this)
                    .setTitle("Delete History")
                    .setMessage("Are you sure you want to delete the selected history?")
                    .setPositiveButton("Delete", (dialog, which) -> deleteSelected())
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    // Format: yyyy-MM-dd (matches MainActivity save format)
                    currentFilterDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year1, monthOfYear + 1, dayOfMonth);
                    loadHistory(currentFilterDate);
                    adapter.notifyDataSetChanged();
                    btnFilter.setText("Filter: " + currentFilterDate);
                    
                    if (history.isEmpty()) {
                        Toast.makeText(this, "No transactions on this date", Toast.LENGTH_SHORT).show();
                    }
                }, year, month, day);
        datePickerDialog.show();
    }

    private void loadHistory(String filterDate) {
        history.clear();
        String query = "SELECT id, type, amount, date FROM history";
        String[] args = null;
        
        if (filterDate != null) {
            query += " WHERE date = ?";
            args = new String[]{filterDate};
        }
        
        query += " ORDER BY id DESC";
        
        Cursor c = database.rawQuery(query, args);
        while (c.moveToNext()) {
            history.add(new Transaction(
                    c.getInt(0),
                    c.getString(1),
                    c.getInt(2),
                    c.getString(3)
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
        invalidateOptionsMenu(); // Hide delete button
        btnFilter.show();
    }
}
