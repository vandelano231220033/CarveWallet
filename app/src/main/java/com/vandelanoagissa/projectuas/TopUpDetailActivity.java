package com.vandelanoagissa.projectuas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TopUpDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_top_up_detail);

        ImageView btnBack = findViewById(R.id.btnBackDetail);
        TextView tvAmount = findViewById(R.id.tvDetailAmount);
        TextView tvMethod = findViewById(R.id.tvDetailMethod);
        Button btnConfirm = findViewById(R.id.btnConfirm);

        int amount = getIntent().getIntExtra("amount", 0);
        String method = getIntent().getStringExtra("method");

        tvAmount.setText("Rp " + amount);
        tvMethod.setText(method);

        btnBack.setOnClickListener(v -> finish());

        btnConfirm.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("topup", amount);
            setResult(RESULT_OK, result);
            finish();
        });
    }
}
