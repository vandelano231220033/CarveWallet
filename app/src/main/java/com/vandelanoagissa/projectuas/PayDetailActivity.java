package com.vandelanoagissa.projectuas;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class PayDetailActivity extends AppCompatActivity {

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
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pay_detail);
        hideSystemUI();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Payment Detail");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvAmount = findViewById(R.id.tvPayDetailAmount);
        TextView tvMethod = findViewById(R.id.tvPayDetailMethod);
        Button btnConfirm = findViewById(R.id.btnPayConfirm);

        int amount = getIntent().getIntExtra("amount", 0);
        String method = getIntent().getStringExtra("method");

        tvAmount.setText("Rp " + amount);
        tvMethod.setText(method);

        btnConfirm.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("pay_amount", amount);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
