package com.vandelanoagissa.projectuas;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class PayActivity extends AppCompatActivity {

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
            // If detail was confirmed, pass it back to MainActivity
            setResult(RESULT_OK, data);
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pay);
        hideSystemUI();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Pay");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        EditText etPayAmount = findViewById(R.id.etPayAmount);
        Button btnPaySubmit = findViewById(R.id.btnPaySubmit);
        RadioGroup rgPayment = findViewById(R.id.rgPaymentMethodPay);

        btnPaySubmit.setOnClickListener(v -> {
            String amountStr = etPayAmount.getText().toString();
            if (!amountStr.isEmpty()) {
                try {
                    int amount = Integer.parseInt(amountStr);

                    // Get selected payment method text
                    int selectedId = rgPayment.getCheckedRadioButtonId();
                    if (selectedId != -1) {
                        RadioButton rb = findViewById(selectedId);
                        String method = rb.getText().toString();

                        // Move to Detail Activity
                        Intent detailIntent = new Intent(this, PayDetailActivity.class);
                        detailIntent.putExtra("amount", amount);
                        detailIntent.putExtra("method", method);
                        startActivityForResult(detailIntent, 200);
                    } else {
                        Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid amount format", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
