package com.example.bioskopapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class AdminActivity extends AppCompatActivity {
    private static final int HALL_LIST_REQUEST_CODE = 1;
    private static final int PICK_IMAGE_REQUEST = 2;
    private Uri selectedImageUri;
    private String imagePath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Za dodavanje sala
        EditText hallName = findViewById(R.id.hallName);
        EditText seatCount = findViewById(R.id.seatCount);
        EditText vipPrice = findViewById(R.id.vipPrice);
        EditText lovePrice = findViewById(R.id.lovePrice);
        EditText regularPrice = findViewById(R.id.regularPrice);
        Button addHallButton = findViewById(R.id.addHallButton);

        // Za dodavanje filmova
        EditText etTitle = findViewById(R.id.etTitle);
        EditText etGenre = findViewById(R.id.etGenre);
        EditText etDuration = findViewById(R.id.etDuration);
        EditText etDate = findViewById(R.id.etDate);
        EditText etTime = findViewById(R.id.etTime);
        Spinner hallSpinner = findViewById(R.id.hallSpinner);
        Button btnAddMovie = findViewById(R.id.btnAddMovie);
        Button btnSelectImage = findViewById(R.id.btnSelectImage);

        DatabaseHelper db = new DatabaseHelper(this);

        // Popuni Spinner sa dostupnim salama
        populateHallSpinner(hallSpinner, db);

        // Image selection
        btnSelectImage.setOnClickListener(v -> openImageSelector());

        // Dodavanje sala
        addHallButton.setOnClickListener(v -> {
            String name = hallName.getText().toString();
            String seatsText = seatCount.getText().toString();
            String vipText = vipPrice.getText().toString();
            String loveText = lovePrice.getText().toString();
            String regularText = regularPrice.getText().toString();

            if (name.isEmpty() || seatsText.isEmpty() || vipText.isEmpty() || loveText.isEmpty() || regularText.isEmpty()) {
                Toast.makeText(this, "Popunite sva polja", Toast.LENGTH_SHORT).show();
                return;
            }

            // Provera da li sala sa istim imenom već postoji
            if (db.doesHallExist(name)) {
                Toast.makeText(this, "Sala sa ovim imenom već postoji!", Toast.LENGTH_SHORT).show();
                return;
            }

            int seats = Integer.parseInt(seatsText);
            double vip = Double.parseDouble(vipText);
            double love = Double.parseDouble(loveText);
            double regular = Double.parseDouble(regularText);

            boolean success = db.insertHall(name, seats, vip, love, regular);

            if (success) {
                Toast.makeText(this, "Sala dodata uspešno!", Toast.LENGTH_SHORT).show();
                hallName.setText("");
                seatCount.setText("");
                vipPrice.setText("");
                lovePrice.setText("");
                regularPrice.setText("");

                // Osveži Spinner nakon dodavanja nove sale
                populateHallSpinner(hallSpinner, db);
            } else {
                Toast.makeText(this, "Greška prilikom dodavanja sale!", Toast.LENGTH_SHORT).show();
            }
        });

        // DatePicker za unos datuma
        etDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        // Formatiraj datum u obliku yyyy-MM-dd
                        etDate.setText(selectedYear + "-" + (selectedMonth + 1) + "-" + selectedDay);
                    }, year, month, day);

            // Ograniči na buduće datume
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });

        // TimePicker za unos vremena
        etTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view, selectedHour, selectedMinute) -> {
                        // Formatiraj vreme u obliku HH:mm
                        etTime.setText(String.format("%02d:%02d", selectedHour, selectedMinute));
                    }, hour, minute, true);

            timePickerDialog.show();
        });

        // Dodavanje filmova
        btnAddMovie.setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String genre = etGenre.getText().toString();
            String durationText = etDuration.getText().toString();
            String date = etDate.getText().toString();
            String time = etTime.getText().toString();
            String selectedHall = hallSpinner.getSelectedItem() != null ? hallSpinner.getSelectedItem().toString() : "";

            if (title.isEmpty() || date.isEmpty() || time.isEmpty() || selectedHall.isEmpty() || genre.isEmpty() || durationText.isEmpty()) {
                Toast.makeText(this, "Popunite sva polja", Toast.LENGTH_SHORT).show();
                return;
            }
            int duration = Integer.parseInt(durationText);

            // Provera da li film već postoji u istoj sali u isto vreme
            if (db.doesMovieExist(selectedHall, date, time)) {
                Toast.makeText(this, "Film već postoji u ovoj sali u ovom vremenu!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.insertMovie(title, date, time, selectedHall, genre, duration, imagePath);

            if (success) {
                Toast.makeText(this, "Film uspešno dodat", Toast.LENGTH_SHORT).show();
                etTitle.setText("");
                etDate.setText("");
                etTime.setText("");
                etGenre.setText("");
                etDuration.setText("");
                imagePath = null;
            } else {
                Toast.makeText(this, "Greška pri dodavanju filma", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openImageSelector() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        // Add these flags for persistent permission
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == HALL_LIST_REQUEST_CODE && resultCode == RESULT_OK) {
            // Refresh spinner when returning from HallListActivity
            DatabaseHelper db = new DatabaseHelper(this);
            Spinner hallSpinner = findViewById(R.id.hallSpinner);
            populateHallSpinner(hallSpinner, db);
        } else if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            // Take persistent permission
            final int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            getContentResolver().takePersistableUriPermission(selectedImageUri, takeFlags);

            imagePath = selectedImageUri.toString();
            Toast.makeText(this, "Slika odabrana", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_halls) {
            // Otvori aktivnosti za sale
            openHallList();
            return true;

        } else if (itemId == R.id.menu_movies) {
            // Otvori aktivnosti za filmove
            openMovieList();
            return true;

        } else if (itemId == R.id.menu_users) {
            // Otvori aktivnosti za prikaz korisnika
            Intent intent = new Intent(this, AdminUsersActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openMovieList() {
        Intent intent = new Intent(this, MovieListActivity.class);
        startActivity(intent);
    }

    // Otvori listu sala
    private void openHallList() {
        Intent intent = new Intent(this, HallListActivity.class);
        startActivityForResult(intent, HALL_LIST_REQUEST_CODE);
    }

    // Metod za popunjavanje Spinner-a sa salama
    private void populateHallSpinner(Spinner spinner, DatabaseHelper db) {
        Cursor cursor = db.getAllHalls();
        ArrayList<String> hallList = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                String hallName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                hallList.add(hallName);
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hallList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }
}