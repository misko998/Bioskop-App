package com.example.bioskopapp;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

public class ReservationsActivity extends BaseActivity {

    private DatabaseHelper db;
    private ListView listViewReservations;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getLayoutInflater().inflate(R.layout.activity_reservations, findViewById(R.id.contentFrame));

        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("userId", -1);

        Log.d("ReservationActivity", "Primljen userId: " + currentUserId);

        db = new DatabaseHelper(this);
        listViewReservations = findViewById(R.id.listViewReservations);

        // Učitavamo rezervacije
        loadReservations();

    }

    private void loadReservations() {
        // Dohvati cursor rezervacija za trenutnog korisnika
        Cursor cursor = db.getReservationsForUser(currentUserId);
        if (cursor != null && cursor.getCount() > 0) {
            cursor.moveToPosition(-1);  // Resetuj poziciju kursora
            while (cursor.moveToNext()) {
                Log.d("ReservationsActivity", "Rezervacija - ID: " + cursor.getInt(cursor.getColumnIndexOrThrow("_id")) +
                        ", Title: " + cursor.getString(cursor.getColumnIndexOrThrow("title")) +
                        ", Date: " + cursor.getString(cursor.getColumnIndexOrThrow("date")) +
                        ", Time: " + cursor.getString(cursor.getColumnIndexOrThrow("time")) +
                        ", Seats: " + cursor.getString(cursor.getColumnIndexOrThrow("seats")));
            }

            String[] from = {"title", "date", "time", "seats"};
            int[] to = {R.id.textTitle, R.id.textDate, R.id.textTime, R.id.textSeats};

            SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                    this,
                    R.layout.reservation_item,
                    cursor,
                    from,
                    to,
                    0
            );

            // Dodaj prilagođeno formatiranje
            adapter.setViewBinder((view, cursor1, columnIndex) -> {
                        int itemId = view.getId();
                        if (itemId == R.id.textTitle) {
                            ((TextView) view).setText("Film: " + cursor1.getString(columnIndex));
                            return true;
                        } else if (itemId == R.id.textDate) {
                            ((TextView) view).setText("Datum: " + cursor1.getString(columnIndex));
                            return true;
                        } else if (itemId == R.id.textTime) {
                            String time = cursor1.getString(columnIndex);
                            ((TextView) view).setText("Vreme prikazivanja: " + time);
                            return true;
                        } else if (itemId == R.id.textSeats) {
                            ((TextView) view).setText("Sedišta: " + cursor1.getString(columnIndex));
                            return true;
                        } else return false;
                    });

            listViewReservations.setAdapter(adapter);
        } else {
            Toast.makeText(this, "Nemate rezervacija!", Toast.LENGTH_SHORT).show();
        }
    }
}
