package com.example.bioskopapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import java.util.Calendar;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MovieListActivity extends AppCompatActivity {

    DatabaseHelper db;
    ListView movieListView;
    SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        db = new DatabaseHelper(this);
        movieListView = findViewById(R.id.movieListView);

        // Prikaz svih filmova
        loadMovies();

        // Klik na film za uređivanje ili brisanje
        movieListView.setOnItemClickListener((parent, view, position, id) -> {
            showEditDeleteDialog(id);
        });
    }

    // Učitavanje filmova iz baze
    private void loadMovies() {
        Cursor cursor = db.getAllMovies();
        if (cursor.getCount() == 0) {
            movieListView.setVisibility(View.GONE);
            TextView emptyMessage = findViewById(R.id.emptyMovieMessage);
            emptyMessage.setVisibility(View.VISIBLE);
        } else {
            movieListView.setVisibility(View.VISIBLE);
            TextView emptyMessage = findViewById(R.id.emptyMovieMessage);
            emptyMessage.setVisibility(View.GONE);
            String[] from = {"title", "genre", "duration", "date", "time", "hall"};
            int[] to = {
            R.id.movieTitleText, R.id.movieGenreText, R.id.movieDurationText,
            R.id.movieDateText, R.id.movieTimeText, R.id.movieHallText};

            adapter = new SimpleCursorAdapter(this, R.layout.movie_item, cursor, from, to, 0);

            // Customizacija podataka u svakom itemu
            adapter.setViewBinder((view, cursor1, columnIndex) -> {
                if (view.getId() == R.id.movieTitleText) {
                    String title = cursor1.getString(columnIndex);
                    ((TextView) view).setText("Ime filma: " + title);
                    return true;
                } else if (view.getId() == R.id.movieGenreText) {
                    String genre = cursor1.getString(columnIndex);
                    ((TextView) view).setText("Žanr: " + genre);
                    return true;
                } else if (view.getId() == R.id.movieDurationText) {
                    int duration = cursor1.getInt(columnIndex);
                    ((TextView) view).setText("Trajanje: " + duration + " minuta");
                    return true;
                } else if (view.getId() == R.id.movieDateText) {
                    String date = cursor1.getString(columnIndex);
                    ((TextView) view).setText("Datum: " + date);
                    return true;
                } else if (view.getId() == R.id.movieTimeText) {
                    String time = cursor1.getString(columnIndex);
                    ((TextView) view).setText("Vreme: " + time);
                    return true;
                } else if (view.getId() == R.id.movieHallText) {
                    String hall = cursor1.getString(columnIndex);
                    ((TextView) view).setText("Projekcija: " + hall);
                    return true;
                }
                return false;
            });


            movieListView.setAdapter(adapter);
        }
    }

    // Prikaz dijaloga za uređivanje ili brisanje filma
    private void showEditDeleteDialog(long movieId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Izaberite opciju");
        builder.setPositiveButton("Uredi", (dialog, which) -> showEditDialog(movieId));
        builder.setNegativeButton("Obriši", (dialog, which) -> deleteMovie(movieId));
        builder.create().show();
    }

    // Prikaz dijaloga za uređivanje filma
    private void showEditDialog(long movieId) {
        Cursor cursor = db.getMovieById(movieId);

        if (cursor.moveToFirst()) {
            String currentTitle = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String currentDate = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            String currentTime = cursor.getString(cursor.getColumnIndexOrThrow("time"));
            String currentHall = cursor.getString(cursor.getColumnIndexOrThrow("hall"));
            String currentGenre = cursor.getString(cursor.getColumnIndexOrThrow("genre"));
            int currentDuration = cursor.getInt(cursor.getColumnIndexOrThrow("duration"));

            cursor.close();

            // Prikaz dijaloga
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_movie, null);
            EditText editTitle = dialogView.findViewById(R.id.editMovieTitle);
            EditText etGenre = dialogView.findViewById(R.id.editMovieGenre);
            EditText etDuration = dialogView.findViewById(R.id.editMovieDuration);
            EditText editDate = dialogView.findViewById(R.id.editMovieDate);
            EditText editTime = dialogView.findViewById(R.id.editMovieTime);
            Spinner hallSpinner = dialogView.findViewById(R.id.editMovieHallSpinner);

            // Postavljanje početnih vrednosti
            editTitle.setText(currentTitle);
            etGenre.setText(currentGenre);
            etDuration.setText(String.valueOf(currentDuration));
            editDate.setText(currentDate);
            editTime.setText(currentTime);

            // DATE PICKER - Kada korisnik klikne na datum, otvara se DatePickerDialog
            editDate.setOnClickListener(v -> {
                Calendar calendar = Calendar.getInstance();
                DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                        (view, year, month, dayOfMonth) -> {
                            String selectedDate = year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", dayOfMonth);
                            editDate.setText(selectedDate);
                        },
                        calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
                datePickerDialog.show();
            });

            // TIME PICKER - Kada korisnik klikne na vreme, otvara se TimePickerDialog
            editTime.setOnClickListener(v -> {
                Calendar calendar = Calendar.getInstance();
                TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                        (view, hourOfDay, minute) -> {
                            String selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                            editTime.setText(selectedTime);
                        },
                        calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
                timePickerDialog.show();
            });

            // Učitavanje i popunjavanje spinnera sa salama
            Cursor hallsCursor = db.getAllHalls();
            List<String> halls = new ArrayList<>();
            int selectedHallPosition = 0;

            if (hallsCursor.moveToFirst()) {
                do {
                    String hallName = hallsCursor.getString(hallsCursor.getColumnIndexOrThrow("name"));
                    halls.add(hallName);
                    if (hallName.equals(currentHall)) {
                        selectedHallPosition = halls.size() - 1;
                    }
                } while (hallsCursor.moveToNext());
            }
            hallsCursor.close();

            ArrayAdapter<String> hallAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, halls);
            hallAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            hallSpinner.setAdapter(hallAdapter);
            hallSpinner.setSelection(selectedHallPosition);

            // Postavljanje dijaloga
            new AlertDialog.Builder(this)
                    .setTitle("Izmeni film")
                    .setView(dialogView)
                    .setPositiveButton("Sačuvaj", (dialog, which) -> {
                        String newTitle = editTitle.getText().toString().trim();
                        String newGenre = etGenre.getText().toString().trim();
                        String newDurationText = etDuration.getText().toString().trim();
                        String newDate = editDate.getText().toString().trim();
                        String newTime = editTime.getText().toString().trim();
                        String newHall = hallSpinner.getSelectedItem().toString();

                        if (newTitle.isEmpty() || newGenre.isEmpty() || newDurationText.isEmpty() ||
                                newDate.isEmpty() || newTime.isEmpty() || newHall.isEmpty()) {
                            Toast.makeText(this, "Sva polja moraju biti popunjena!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int newDuration = Integer.parseInt(newDurationText);

                        // Provera da li u tom terminu već postoji drugi film (osim trenutnog)
                        if (db.doesMovieExistExcludeCurrent(movieId, newHall, newDate, newTime)) {
                            Toast.makeText(this, "Film za izabranu salu, datum i vreme već postoji!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Ažuriraj film u bazi
                        boolean success = db.updateMovie(movieId, newTitle, newDate, newTime, newHall, newGenre, newDuration);

                        if (success) {
                            Toast.makeText(this, "Film uspešno izmenjen", Toast.LENGTH_SHORT).show();
                            loadMovies();
                        } else {
                            Toast.makeText(this, "Greška pri izmeni filma", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Odustani", null)
                    .create().show();
        }
    }


//    private List<String> getAvailableHalls() {
//        List<String> halls = new ArrayList<>();
//        Cursor cursor = db.getAllHalls();
//        if (cursor.moveToFirst()) {
//            do {
//                halls.add(cursor.getString(cursor.getColumnIndexOrThrow("name")));
//            } while (cursor.moveToNext());
//        }
//        cursor.close();
//        return halls;
//    }

    // Brisanje filma
    private void deleteMovie(long movieId) {
        boolean success = db.deleteMovie(movieId);
        if (success) {
            Toast.makeText(this, "Film uspešno obrisan", Toast.LENGTH_SHORT).show();
            loadMovies();
        } else {
            Toast.makeText(this, "Greška pri brisanju filma", Toast.LENGTH_SHORT).show();
        }
    }
}
