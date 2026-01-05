package com.vandelanoagissa.projectuas;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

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
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == 1) { // Top Up
                int topupAmount = data.getIntExtra("topup", 0);
                saldo += topupAmount;
                tvSaldo.setText("Rp " + saldo);

                if (database != null) {
                    database.execSQL("INSERT INTO history (type, amount) VALUES (?,?)", new Object[]{"TOPUP", topupAmount});
                    updateSaldo();
                }
            } else if (requestCode == 2) { // Pay
                int payAmount = data.getIntExtra("pay_amount", 0);
                if (saldo >= payAmount) {
                    saldo -= payAmount;
                    tvSaldo.setText("Rp " + saldo);

                    if (database != null) {
                        database.execSQL("INSERT INTO history (type, amount) VALUES (?,?)", new Object[]{"PAY", payAmount});
                        updateSaldo();
                    }
                } else {
                    Toast.makeText(this, "Insufficient balance", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvSaldo = findViewById(R.id.tvSaldo);
        
        // Use View instead of Button to avoid ClassCastException
        View btnTopUp = findViewById(R.id.btnTopUp);
        View btnPay = findViewById(R.id.btnPay);
        View btnHistory = findViewById(R.id.btnHistory);

        db = new DatabaseHelper(this);
        database = db.getWritableDatabase();

        Cursor c = database.rawQuery("SELECT amount FROM balance", null);
        if (c.moveToFirst()) {
            saldo = c.getInt(0);
        }
        c.close();
        tvSaldo.setText("Rp " + saldo);

        btnPay.setOnClickListener(v -> {
            Intent intent = new Intent(this, PayActivity.class);
            startActivityForResult(intent, 2);
        });

        btnTopUp.setOnClickListener(v -> {
            Intent intent = new Intent(this, TopUpActivity.class);
            startActivityForResult(intent, 1);
        });

        btnHistory.setOnClickListener(v -> {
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
