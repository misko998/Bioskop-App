package com.example.bioskopapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;

public class UserActivity extends BaseActivity {

    private DatabaseHelper db;
    private GridView moviesGridView;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getLayoutInflater().inflate(R.layout.activity_user, findViewById(R.id.contentFrame));

        // Učitavanje podataka korisnika iz SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("userId", -1);
        String name = sharedPreferences.getString("name", "Korisnik");
        String surname = sharedPreferences.getString("surname", "");

        if (currentUserId == -1) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        Log.d("UserActivity", "Ulogovan korisnik ID: " + currentUserId + ", Ime: " + name + ", Prezime: " + surname);

        // Inicijalizacija baze
        db = new DatabaseHelper(this);

        TextView welcomeText = findViewById(R.id.welcomeText);
        welcomeText.setText("Dobrodošao " + name + " " + surname + "!");

        // Postavljanje GridView-a sa filmovima
        moviesGridView = findViewById(R.id.moviesGridView);
        loadMovies();

        // Klik na film otvara stranicu za izbor projekcije
        moviesGridView.setOnItemClickListener((parent, view, position, rowId) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            int realId = c.getInt(c.getColumnIndexOrThrow("_id"));
            String movieTitle = c.getString(c.getColumnIndexOrThrow("title"));
            Log.d("UserActivity", "Odabran film ID: " + movieTitle);

            Intent intent = new Intent(UserActivity.this, ProjectionSelectionActivity.class);
            intent.putExtra("userId", currentUserId);
            intent.putExtra("movieTitle", movieTitle);
            intent.putExtra("movieId", realId);
            startActivity(intent);
        });
    }

    // Učitavanje filmova iz baze i prikazivanje u GridView-u
    private void loadMovies() {
        Cursor cursor = db.getAllUniqueMovies();
        if (cursor != null && cursor.getCount() > 0) {
            String[] from = {"title", "genre", "duration", "imagePath"};
            int[] to = {R.id.movieTitleText, R.id.movieGenreText, R.id.movieDurationText, R.id.movieImage};

            SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                    this,
                    R.layout.movie_card_item,
                    cursor,
                    from,
                    to,
                    0
            );

            adapter.setViewBinder((view, cursor1, columnIndex) -> {
                int viewId = view.getId();

                if (viewId == R.id.movieGenreText) {
                    String genre = cursor1.getString(columnIndex);
                    ((TextView) view).setText("Žanr: " + genre);
                    return true;
                } else if (viewId == R.id.movieDurationText) {
                    int duration = cursor1.getInt(columnIndex);
                    ((TextView) view).setText("Trajanje: " + duration + " minuta");
                    return true;
                } else if (viewId == R.id.movieImage) {
                    String imagePath = cursor1.getString(columnIndex);
                    if (imagePath != null && !imagePath.isEmpty()) {
                        // Use Glide to load the image
                        Glide.with(UserActivity.this)
                                .load(Uri.parse(imagePath))
                                .into((ImageView) view);
                    } else {
                        // Set a default image if no image is available
                        ((ImageView) view).setImageResource(R.drawable.sample_movie_poster);
                    }
                    return true;
                }
                return false;
            });
            moviesGridView.setAdapter(adapter);
        }


        else {
            Toast.makeText(this, "Trenutno nema dostupnih filmova.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_home) {
            return true;
        } else if (itemId == R.id.nav_reservations) {
            startActivity(new Intent(this, ReservationsActivity.class).putExtra("userId", currentUserId));
            return true;
        } else if (itemId == R.id.nav_deposit) {
            startActivity(new Intent(this, DepositActivity.class).putExtra("userId", currentUserId));
            return true;
        } else if (itemId == R.id.nav_logout) {
            logoutUser();
            return true;
        }
        return false;
    }

    private void logoutUser() {
        getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}