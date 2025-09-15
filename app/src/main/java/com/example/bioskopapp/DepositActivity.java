package com.example.bioskopapp;

//import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
//import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DepositActivity extends BaseActivity {

    private int userId;
    private DatabaseHelper db;
    private TextView balanceText;
    private EditText amountInput;
    private Button depositButton;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_deposit);
        getLayoutInflater().inflate(R.layout.activity_deposit, findViewById(R.id.contentFrame));
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("userId", -1);
//        userId = getIntent().getIntExtra("userId", -1);
        Log.d("DepositActivity", "Primljen userId: " + currentUserId);

        db = new DatabaseHelper(this);

        balanceText = findViewById(R.id.balanceText);
        amountInput = findViewById(R.id.amountInput);
        depositButton = findViewById(R.id.depositButton);

        updateBalanceDisplay();

        depositButton.setOnClickListener(v -> addFunds());
    }

    private void updateBalanceDisplay() {
        double balance = db.getUserBalance(currentUserId);
        balanceText.setText("Raspoloživa sredstva: " + balance + " RSD");
    }

    private void addFunds() {
        String amountStr = amountInput.getText().toString();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Unesite iznos", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        if (amount <= 0) {
            Toast.makeText(this, "Unesite validan iznos", Toast.LENGTH_SHORT).show();
            return;
        }

        double currentBalance = db.getUserBalance(currentUserId);
        double newBalance = currentBalance + amount;
        db.updateUserBalance(currentUserId, newBalance);

        Toast.makeText(this, "Sredstva uspešno dodata!", Toast.LENGTH_SHORT).show();
        updateBalanceDisplay();
        amountInput.setText("");
    }
}
