package com.vandelanoagissa.projectuas;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    ArrayList<Transaction> historyList = new ArrayList<>();

    DatabaseHelper db;
    SQLiteDatabase database;
    private int saldo = 0;
    private TextView tvSaldo;
    private ImageView scanQrButton;
    private ImageView profileImage;
    private static final int SCAN_QR_REQUEST = 3;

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
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            if (requestCode == 1) { // Top Up
                int topupAmount = data.getIntExtra("topup", 0);
                saldo += topupAmount;
                tvSaldo.setText("Rp " + saldo);

                if (database != null) {
                    database.execSQL("INSERT INTO history (type, amount, date) VALUES (?,?,?)", 
                            new Object[]{"TOPUP", topupAmount, currentDate});
                    updateSaldo();
                }
            } else if (requestCode == 2 || requestCode == SCAN_QR_REQUEST) { // Pay
                int payAmount = data.getIntExtra("pay_amount", 0);
                if (saldo >= payAmount) {
                    saldo -= payAmount;
                    tvSaldo.setText("Rp " + saldo);

                    if (database != null) {
                        database.execSQL("INSERT INTO history (type, amount, date) VALUES (?,?,?)", 
                                new Object[]{"PAY", payAmount, currentDate});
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

        hideSystemUI();

        tvSaldo = findViewById(R.id.tvSaldo);
        scanQrButton = findViewById(R.id.scan_qr_button);
        profileImage = findViewById(R.id.profile_image);
        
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

        profileImage.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });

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

        scanQrButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ScanQRActivity.class);
            startActivityForResult(intent, SCAN_QR_REQUEST);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileImage();
    }

    void updateSaldo() {
        if (database != null) {
            database.execSQL("UPDATE balance SET amount = ?", new Object[]{saldo});
        }
    }

    private void loadProfileImage() {
        SharedPreferences prefs = getSharedPreferences("ProfilePrefs", MODE_PRIVATE);
        String imageUriString = prefs.getString("imageUri", null);

        if (imageUriString != null) {
            profileImage.setImageURI(Uri.parse(imageUriString));
        }
    }
}
