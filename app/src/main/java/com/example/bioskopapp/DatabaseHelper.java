package com.example.bioskopapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "Users.db", null, 11);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "surname TEXT, " +
                "email TEXT, " +
                "password TEXT, " +
                "phone TEXT, " +
                "username TEXT, " +
                "balance REAL DEFAULT 0)");

        db.execSQL("CREATE TABLE movies (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "date TEXT, " +
                "time TEXT, " +
                "hall TEXT, " +
                "genre TEXT, " +
                "duration INTEGER, " +
                "imagePath TEXT)");

        db.execSQL("CREATE TABLE halls (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "seats INTEGER, " +
                "vip_price REAL, " +
                "love_price REAL, " +
                "regular_price REAL)");

        db.execSQL("CREATE TABLE reservations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "movie_id INTEGER, " +
                "date TEXT, " +
                "time TEXT, " +
                "seats TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES users(id), " +
                "FOREIGN KEY(movie_id) REFERENCES movies(id))");


        ContentValues adminValues = new ContentValues();
        adminValues.put("name", "Admin");
        adminValues.put("surname", "Admin");
        adminValues.put("email", "admin@bioskop.com");
        adminValues.put("password", "admin123");
        adminValues.put("phone", "0000000000");
        adminValues.put("username", "admin");
        db.insert("users", null, adminValues);
    }


@Override
public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    db.execSQL("DROP TABLE IF EXISTS users");
    db.execSQL("DROP TABLE IF EXISTS movies");
    db.execSQL("DROP TABLE IF EXISTS halls");
    db.execSQL("DROP TABLE IF EXISTS reservations");
    onCreate(db);
}
    public boolean insertUser(String name, String surname, String email, String password, String phone, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("surname", surname);
        values.put("email", email);
        values.put("password", password);
        values.put("phone", phone);
        values.put("username", username);

        long result = db.insert("users", null, values);
        return result != -1;
    }

    public boolean insertReservation(int userId, int movieId, String date, String time, String seats) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("movie_id", movieId);
        values.put("date", date);
        values.put("time", time);
        values.put("seats", seats);

        long result = db.insert("reservations", null, values);
        return result != -1;
    }
    public Cursor getReservationsForUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Pridruži reservations i movies
        return db.rawQuery(
                "SELECT reservations.id AS _id, movies.title, reservations.date, reservations.time, reservations.seats " +
                        "FROM reservations JOIN movies ON reservations.movie_id = movies.id " +
                        "WHERE reservations.user_id = ?",
                new String[]{String.valueOf(userId)}
        );
    }
    public boolean doesUsernameExist(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE username = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public User getUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, name, surname FROM users WHERE email = ? AND password = ?",
                new String[]{email, password}
        );
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            Integer id = cursor.getInt(0);
            String name = cursor.getString(1);
            String surname = cursor.getString(2);
            user = new User(id, name, surname);
        }
        if (cursor != null) {
            cursor.close();
        }
        return user;
    }


    public boolean insertHall(String name, int seats, double vipPrice, double lovePrice, double regularPrice) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("seats", seats);
        values.put("vip_price", vipPrice);
        values.put("love_price", lovePrice);
        values.put("regular_price", regularPrice);
        long result = db.insert("halls", null, values);
        return result != -1;
    }

    public boolean insertMovie(String title, String date, String time, String hall, String genre, Integer duration, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("date", date);
        values.put("time", time);
        values.put("hall", hall);
        values.put("genre", genre);
        values.put("duration", duration);
        values.put("imagePath", imagePath);

        long result = db.insert("movies", null, values);
        return result != -1;
    }


    public boolean isAdmin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE email = ? AND password = ? AND username = ?",
                new String[]{email, password, "admin"}
        );
        boolean isAdmin = cursor.moveToFirst();
        if (cursor != null) {
            cursor.close();
        }
        return isAdmin;
    }

    public Cursor getAllMovies() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id as _id, title, date, time, hall, genre, duration FROM movies", null);
    }

    public Cursor getMovieById(long id) {
        android.util.Log.d("DatabaseHelper", "getMovieById: tražim film sa ID = " + id);
        return getReadableDatabase().rawQuery("SELECT * FROM movies WHERE id = ?", new String[]{String.valueOf(id)});
    }

    public boolean updateMovie(long id, String title, String date, String time, String hall, String genre, Integer duration) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("date", date);
        values.put("time", time);
        values.put("hall", hall);
        values.put("genre", genre);
        values.put("duration", duration);

        return getWritableDatabase().update("movies", values, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteMovie(long id) {
        return getWritableDatabase().delete("movies", "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean doesMovieExist(String hall, String date, String time) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT 1 FROM movies WHERE hall = ? AND date = ? AND time = ?",
                new String[]{hall, date, time});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public Cursor getAllUniqueMovies() {
        SQLiteDatabase db = this.getReadableDatabase();
        // Add imagePath to the SELECT statement
        return db.rawQuery("SELECT MIN(id) AS _id, title, genre, duration, imagePath FROM movies GROUP BY title", null);
    }


    public Cursor getProjectionsForMovieTitle(String title) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT date, time, hall FROM movies WHERE title = ?",
                new String[]{title}
        );
    }

    // Provera da li već postoji film u istom terminu i sali, ali isključujemo trenutni film
    public boolean doesMovieExistExcludeCurrent(long movieId, String hall, String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM movies WHERE hall = ? AND date = ? AND time = ? AND id != ?",
                new String[]{hall, date, time, String.valueOf(movieId)}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id AS _id, name, surname, email, phone, username FROM users", null);
    }


    public Cursor getAllHalls() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id as _id, name, seats, vip_price, love_price, regular_price FROM halls", null);
    }

    // Dodato: Dohvatanje određene sale po ID-u
    public Cursor getHallById(long hallId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM halls WHERE id = ?", new String[]{String.valueOf(hallId)});
    }


    public Cursor getHallByName(String hallName) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM halls WHERE name = ?", new String[]{hallName});
    }

    // Dodato: Ažuriranje podataka o sali
    public boolean updateHall(long hallId, String name, int seats, double vipPrice, double lovePrice, double regularPrice) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("seats", seats);
        values.put("vip_price", vipPrice);
        values.put("love_price", lovePrice);
        values.put("regular_price", regularPrice);

        int rowsUpdated = db.update("halls", values, "id = ?", new String[]{String.valueOf(hallId)});
        return rowsUpdated > 0;
    }

    // Dodato: Brisanje sale po ID-u
    public boolean deleteHall(long hallId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete("halls", "id = ?", new String[]{String.valueOf(hallId)});
        return rowsDeleted > 0;
    }


    public boolean doesHallExist(String name) {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT 1 FROM halls WHERE name = ?", new String[]{name});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public Cursor getProjectionsForMovie(int movieId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT DISTINCT date, time FROM movies WHERE id = ?", new String[]{String.valueOf(movieId)});
    }

    public List<String> getAvailableDatesForMovie(int movieId) {
        List<String> dates = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT date FROM schedules WHERE movie_id = ?", new String[]{String.valueOf(movieId)});
        while (cursor.moveToNext()) {
            dates.add(cursor.getString(0));
        }
        cursor.close();
        return dates;
    }

    public List<String> getAvailableTimesForMovie(int movieId, String date) {
        List<String> times = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT time FROM schedules WHERE movie_id = ? AND date = ?", new String[]{String.valueOf(movieId), date});
        while (cursor.moveToNext()) {
            times.add(cursor.getString(0));
        }
        cursor.close();
        return times;
    }
    // Dohvatanje balansa korisnika
    public double getUserBalance(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT balance FROM users WHERE id = ?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            double balance = cursor.getDouble(0);
            cursor.close();
            return balance;
        }
        cursor.close();
        return 0.0; // Podrazumevani iznos
    }

    // Ažuriranje balansa korisnika
    public boolean updateUserBalance(int userId, double newBalance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("balance", newBalance);
        return db.update("users", values, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

}
