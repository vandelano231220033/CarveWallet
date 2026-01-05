package com.vandelanoagissa.projectuas;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ArrayList<Transaction> historyList = new ArrayList<>();

    DatabaseHelper db;
    SQLiteDatabase database;
    private int saldo = 0;
    private TextView tvSaldo;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            int topupAmount = data.getIntExtra("topup", 0);
            saldo += topupAmount;
            tvSaldo.setText("Saldo: Rp " + saldo);

            // Record to history and update balance
            if (database != null) {
                database.execSQL("INSERT INTO history (type, amount) VALUES (?,?)", new Object[]{"TOPUP", topupAmount});
                updateSaldo();
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Initialize Views FIRST
        tvSaldo = findViewById(R.id.tvSaldo);
        Button btnTopUp = findViewById(R.id.btnTopUp);
        Button btnPay = findViewById(R.id.btnPay);

        db = new DatabaseHelper(this);
        database = db.getWritableDatabase();

        // 2. Load initial balance from Database
        Cursor c = database.rawQuery("SELECT amount FROM balance", null);
        if (c.moveToFirst()) {
            saldo = c.getInt(0);
        }
        c.close();
        tvSaldo.setText("Saldo: Rp " + saldo);

        // 3. Setup Listeners
        btnPay.setOnClickListener(v -> {
            int bayar = 10000;
            if (saldo >= bayar) {
                saldo -= bayar;
                tvSaldo.setText("Saldo: Rp " + saldo);
                
                // Save to history and database
                database.execSQL("INSERT INTO history (type, amount) VALUES (?,?)", new Object[]{"PAY", bayar});
                updateSaldo();
            }
        });

        btnTopUp.setOnClickListener(v -> {
            Intent intent = new Intent(this, TopUpActivity.class);
            startActivityForResult(intent, 1);
        });

        // Click on saldo to see history
        tvSaldo.setOnClickListener(v -> {
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    void updateSaldo() {
        if (database != null) {
            database.execSQL("UPDATE balance SET amount = ?", new Object[]{saldo});
        }
    }
}
