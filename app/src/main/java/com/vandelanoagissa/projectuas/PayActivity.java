package com.vandelanoagissa.projectuas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PayActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pay);

        ImageView btnBack = findViewById(R.id.btnBackPay);
        EditText etPayAmount = findViewById(R.id.etPayAmount);
        Button btnPaySubmit = findViewById(R.id.btnPaySubmit);

        btnBack.setOnClickListener(v -> finish());

        btnPaySubmit.setOnClickListener(v -> {
            String amountStr = etPayAmount.getText().toString();
            if (!amountStr.isEmpty()) {
                int amount = Integer.parseInt(amountStr);
                Intent result = new Intent();
                result.putExtra("pay_amount", amount);
                setResult(RESULT_OK, result);
                finish();
            } else {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
