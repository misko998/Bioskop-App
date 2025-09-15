package com.example.bioskopapp;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ProjectionSelectionActivity extends BaseActivity {

    private int movieId;
    private String selectedDate;
    private String selectedTime;

    private HashMap<String, List<String>> dateToTimesMap = new HashMap<>();
    private Button btnShowSeatingPlan;
    private DatabaseHelper db;

    // UI reference
    private Spinner dateSpinner, timeSpinner;
    private EditText vipSeatsInput, loveSeatsInput, standardSeatsInput;  // EditText da korisnik moze kucati
    private TextView priceInfoText, totalPriceText;
    private Button confirmButton;

    // Cene
    private double vipPrice;
    private double lovePrice;
    private double regularPrice;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_projection_selection);
        getLayoutInflater().inflate(R.layout.activity_projection_selection, findViewById(R.id.contentFrame));
        userId = getIntent().getIntExtra("userId", -1);
        Log.d("ProjectionSelectionActivity", "Primljen user: " + userId);
        // Primljen ID filma iz Intenta
        movieId = getIntent().getIntExtra("movieId", -1);
        Log.d("ProjectionSelectionActivity", "Primljen movieId iz Intenta: " + movieId);
        // Inicijalizacija UI
        btnShowSeatingPlan = findViewById(R.id.btnShowSeatingPlan);

        // Klik na dugme za prikaz rasporeda sale
        btnShowSeatingPlan.setOnClickListener(v -> showSeatingPlanDialog());
        db = new DatabaseHelper(this);

        // Povezivanje sa UI elementima
        dateSpinner = findViewById(R.id.dateSpinner);
        timeSpinner = findViewById(R.id.timeSpinner);
        vipSeatsInput = findViewById(R.id.vipSeatsInput);
        loveSeatsInput = findViewById(R.id.loveSeatsInput);
        standardSeatsInput = findViewById(R.id.standardSeatsInput);
        priceInfoText = findViewById(R.id.priceInfoText);
        totalPriceText = findViewById(R.id.totalPriceText);
        confirmButton = findViewById(R.id.confirmButton);

        // Dohvatanje hall iz tabele movies
        Cursor movieCursor = db.getMovieById(movieId);
        if (movieCursor != null && movieCursor.moveToFirst()) {
            String hallName = movieCursor.getString(movieCursor.getColumnIndexOrThrow("hall"));
            movieCursor.close();

            // Dohvatanje cena iz halls
            Cursor hallCursor = db.getHallByName(hallName);
            if (hallCursor != null && hallCursor.moveToFirst()) {
                vipPrice = hallCursor.getDouble(hallCursor.getColumnIndexOrThrow("vip_price"));
                lovePrice = hallCursor.getDouble(hallCursor.getColumnIndexOrThrow("love_price"));
                regularPrice = hallCursor.getDouble(hallCursor.getColumnIndexOrThrow("regular_price"));

                priceInfoText.setText(
                        "Cene karata:\n" +
                                "VIP: " + vipPrice + " RSD\n" +
                                "Ljubavna: " + lovePrice + " RSD\n" +
                                "Standard: " + regularPrice + " RSD"
                );
                hallCursor.close();

                // Učitaj projekcije (datume i vremena) za film
                loadProjections();

            } else {
                Toast.makeText(this, "Nije moguće pronaći salu: " + hallName, Toast.LENGTH_SHORT).show();
                if (hallCursor != null) hallCursor.close();
            }
        } else {
            Toast.makeText(this, "Nije moguće pronaći film!", Toast.LENGTH_SHORT).show();
            if (movieCursor != null) movieCursor.close();
        }

        // Klik "Potvrdi" - pozivamo metod onConfirmClicked
        confirmButton.setOnClickListener(v -> onConfirmClicked());
    }


    /**
     * Ucitavanje projekcija (date,time) za film
     */
    private void loadProjections() {
        String movieTitle = getIntent().getStringExtra("movieTitle");
        Cursor projectionCursor = db.getProjectionsForMovieTitle(movieTitle);

        List<String> availableDates = new ArrayList<>();
        HashMap<String, List<String>> dateToTimesMap = new HashMap<>();

        if (projectionCursor != null && projectionCursor.moveToFirst()) {
            do {
                String date = projectionCursor.getString(projectionCursor.getColumnIndexOrThrow("date"));
                String time = projectionCursor.getString(projectionCursor.getColumnIndexOrThrow("time"));

                if (!availableDates.contains(date)) {
                    availableDates.add(date);
                }

                if (!dateToTimesMap.containsKey(date)) {
                    dateToTimesMap.put(date, new ArrayList<>());
                }
                dateToTimesMap.get(date).add(time);

            } while (projectionCursor.moveToNext());
            projectionCursor.close();
        }

        if (availableDates.isEmpty()) {
            Toast.makeText(this, "Nema dostupnih termina za ovaj film.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Prikaz datuma i vremena u spinnerima
        updateDateSpinner(availableDates, dateToTimesMap);
    }


private void updateDateSpinner(List<String> availableDates, HashMap<String, List<String>> dateToTimesMap) {
    ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, availableDates);
    dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    dateSpinner.setAdapter(dateAdapter);

    selectedDate = availableDates.get(0);
    updateTimesSpinner(dateToTimesMap.get(selectedDate));

    dateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            selectedDate = availableDates.get(position);
            List<String> times = dateToTimesMap.get(selectedDate);
            updateTimesSpinner(times);
            Log.d("ProjectionSelectionActivity", "Izabran datum: " + selectedDate + ", dostupna vremena: " + times);
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {}
    });
}

    /**
     * Ažuriranje spinnera sa vremenima
     */
    private void updateTimesSpinner(List<String> times) {
        if (times == null || times.isEmpty()) {
            ArrayAdapter<String> emptyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>());
            timeSpinner.setAdapter(emptyAdapter);
            selectedTime = null;
        } else {
            ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, times);
            timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            timeSpinner.setAdapter(timeAdapter);

            // Automatski postavi prvi termin kao izabrano vreme
            selectedTime = times.get(0);
            Log.d("ProjectionSelectionActivity", "Podrazumevano izabrano vreme (u spinneru): " + selectedTime);
        }

        // Postavi listener koji će ažurirati `selectedTime` kada korisnik ručno promeni vreme
        timeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedTime = (String) parent.getItemAtPosition(position);
                Log.d("ProjectionSelectionActivity", "Ručno izabrano vreme: " + selectedTime);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Ako ništa nije selektovano, ne radi ništa
            }
        });
    }

    private void onConfirmClicked() {
        // Uzmi unete vrednosti (ako su prazne, pretvaramo ih u "0")
        int vipCount = parseIntSafe(vipSeatsInput.getText().toString());
        int loveCount = parseIntSafe(loveSeatsInput.getText().toString());
        int standardCount = parseIntSafe(standardSeatsInput.getText().toString());

        int totalSeats = vipCount + loveCount + standardCount;
        if (totalSeats == 0) {
            Toast.makeText(this, "Izaberite bar jednu kartu (VIP, ljubavna ili standard).", Toast.LENGTH_SHORT).show();
            return;
        }

        // Prikazi dijalog za potvrdu
        showSelectionDialog(vipCount, loveCount, standardCount, userId);
    }

    /**
     * Metod za prikaz dijaloga gde se dinamicki ispisuju izabrane karte
     */
    private void showSelectionDialog(int vipCount, int loveCount, int standardCount, int userId) {
        StringBuilder messageBuilder = new StringBuilder();
        StringBuilder seatsStringBuilder = new StringBuilder();

        if (vipCount > 0) {
            messageBuilder.append("Izabrali ste ").append(vipCount).append(" sedišta za VIP.\n");
            seatsStringBuilder.append("VIP: ").append(vipCount).append(" sedišta\n");
        }
        if (loveCount > 0) {
            messageBuilder.append("Izabrali ste ").append(loveCount).append(" sedišta za Ljubavna.\n");
            seatsStringBuilder.append("LJUBAVNA: ").append(loveCount).append(" sedišta\n");
        }
        if (standardCount > 0) {
            messageBuilder.append("Izabrali ste ").append(standardCount).append(" sedišta za Standard.\n");
            seatsStringBuilder.append("Standard: ").append(standardCount).append(" sedišta\n");
        }

        // Izračunavanje ukupne cene
        double totalPrice = (vipCount * vipPrice) + (loveCount * lovePrice) + (standardCount * regularPrice);
        messageBuilder.append("\nUkupna cena je: ").append(totalPrice).append(" RSD");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Potvrda izbora");
        builder.setMessage(messageBuilder.toString().trim());

        // Dugme "Rezerviši"
        builder.setPositiveButton("Rezerviši", (dialog, which) -> {
            double currentBalance = db.getUserBalance(userId);
            String seatsString = seatsStringBuilder.toString().trim();
            Log.d("ProjectionSelectionActivity", "Rezervacija - Izabrano vreme: " + selectedTime);
            if(currentBalance >= totalPrice){
                db.updateUserBalance(userId, currentBalance - totalPrice);
                db.insertReservation(userId, movieId, selectedDate, selectedTime, seatsString);
                Toast.makeText(this, "Rezervacija uspešna! Preostali saldo: " + (currentBalance - totalPrice) + " RSD", Toast.LENGTH_LONG).show();
                finish();
            } else{
                Toast.makeText(this, "Nemate dovoljno sredstava na računu!", Toast.LENGTH_LONG).show();
            }



        });

        builder.setNegativeButton("Otkaži", (dialog, which) -> dialog.dismiss());

        builder.show();
    }


    /**
     * Metod za prikaz dijaloga sa rasporedom sedišta u sali.
     */
    private void showSeatingPlanDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_seating_plan, null);

        builder.setView(dialogView);
        builder.setTitle("Raspored sedišta");

        // Dodajemo dugme za zatvaranje dijaloga
        builder.setPositiveButton("Zatvori", (dialog, which) -> dialog.dismiss());

        AlertDialog seatingDialog = builder.create();
        seatingDialog.show();
    }

    /**
     * Pomoćni metod: ako je input prazan ili nevalidan, vraca 0
     */
    private int parseIntSafe(String input) {
        if (input.isEmpty()) return 0;
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
