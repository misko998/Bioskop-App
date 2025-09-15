package com.example.bioskopapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MovieDetailsActivity extends AppCompatActivity {

    private Spinner dateSpinner, timeSpinner;
    private TextView vipPriceText, lovePriceText, standardPriceText, totalPriceText;
    private EditText vipInput, loveInput, standardInput; // Koristimo EditText umesto TextView
    private Button confirmButton;
    private DatabaseHelper db;
    private int movieId;

    // Polja za cene
    private double vipPrice;
    private double lovePrice;
    private double regularPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        db = new DatabaseHelper(this);
        movieId = getIntent().getIntExtra("movieId", -1);

        dateSpinner = findViewById(R.id.dateSpinner);
        timeSpinner = findViewById(R.id.timeSpinner);
        vipPriceText = findViewById(R.id.vipPriceText);
        lovePriceText = findViewById(R.id.lovePriceText);
        standardPriceText = findViewById(R.id.standardPriceText);
        vipInput = findViewById(R.id.vipInput);
        loveInput = findViewById(R.id.loveInput);
        standardInput = findViewById(R.id.standardInput);
        confirmButton = findViewById(R.id.confirmButton);
        totalPriceText = findViewById(R.id.totalPriceText);

        displayPrices();      // Prikaz cene iz tabele halls
        loadDates();          // Učitavanje datuma iz schedules (ili movies, zavisno od logike)

        dateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedDate = (String) dateSpinner.getSelectedItem();
                loadTimes(selectedDate);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        confirmButton.setOnClickListener(v -> calculateTotalPrice());
    }

    private void displayPrices() {
        Cursor movieCursor = db.getMovieById(movieId);
        if (movieCursor != null && movieCursor.moveToFirst()) {
            // 1. Uzmemo naziv sale iz tabele movies
            String hallName = movieCursor.getString(movieCursor.getColumnIndexOrThrow("hall"));
            movieCursor.close();

            // 2. Uzmemo cene iz tabele halls
            Cursor hallCursor = db.getHallByName(hallName);
            if (hallCursor != null && hallCursor.moveToFirst()) {
                vipPrice = hallCursor.getDouble(hallCursor.getColumnIndexOrThrow("vip_price"));
                lovePrice = hallCursor.getDouble(hallCursor.getColumnIndexOrThrow("love_price"));
                regularPrice = hallCursor.getDouble(hallCursor.getColumnIndexOrThrow("regular_price"));

                vipPriceText.setText("VIP karta: " + vipPrice + " RSD");
                lovePriceText.setText("Ljubavna karta: " + lovePrice + " RSD");
                standardPriceText.setText("Standard karta: " + regularPrice + " RSD");
                hallCursor.close();
            } else {
                Toast.makeText(this, "Nije moguće pronaći cene za izabranu salu.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Nije moguće pronaći film!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadDates() {
        // Pretpostavljamo da datume čuvaš u nekoj tabeli schedules
        // ili da su u samoj movies, ali ovde navodiš getAvailableDatesForMovie
        List<String> dates = db.getAvailableDatesForMovie(movieId);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dates);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dateSpinner.setAdapter(adapter);
    }

    private void loadTimes(String date) {
        List<String> times = db.getAvailableTimesForMovie(movieId, date);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, times);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        timeSpinner.setAdapter(adapter);
    }

    private void calculateTotalPrice() {
        try {
            int vipCount = Integer.parseInt(vipInput.getText().toString());
            int loveCount = Integer.parseInt(loveInput.getText().toString());
            int standardCount = Integer.parseInt(standardInput.getText().toString());

            double totalPrice = (vipCount * vipPrice) + (loveCount * lovePrice) + (standardCount * regularPrice);
            totalPriceText.setText("Ukupna cena je: " + totalPrice + " RSD");

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Unesite validan broj karata.", Toast.LENGTH_SHORT).show();
        }
    }
}
