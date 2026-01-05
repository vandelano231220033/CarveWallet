package com.vandelanoagissa.projectuas;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    DatabaseHelper db;
    SQLiteDatabase database;
    ArrayList<Transaction> history = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = new DatabaseHelper(this);
        database = db.getReadableDatabase();

        RecyclerView rv = findViewById(R.id.rvHistory);
        rv.setLayoutManager(new LinearLayoutManager(this));

        Cursor c = database.rawQuery("SELECT type, amount FROM history", null);
        while (c.moveToNext()) {
            history.add(new Transaction(
                    c.getString(0),
                    c.getInt(1)
            ));
        }
        c.close();

        rv.setAdapter(new HistoryAdapter(history));



    }
}
