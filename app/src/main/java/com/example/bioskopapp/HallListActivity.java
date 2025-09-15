package com.example.bioskopapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HallListActivity extends AppCompatActivity {

    DatabaseHelper db;
    ListView hallListView;
    SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hall_list);

        db = new DatabaseHelper(this);
        hallListView = findViewById(R.id.hallListView);

        // Prikaz sala
        loadHalls();

        // Kada korisnik klikne na salu (za uređivanje ili brisanje)
        hallListView.setOnItemClickListener((parent, view, position, id) -> {
            showEditDeleteDialog(id);
        });
    }

    // Učitaj sale iz baze
    private void loadHalls() {
        Cursor cursor = db.getAllHalls();
        if (cursor.getCount() == 0) {
            // Ako nema sala
            hallListView.setVisibility(View.GONE); // Sakrij ListView
            TextView emptyMessage = findViewById(R.id.emptyHallMessage);
            emptyMessage.setVisibility(View.VISIBLE); // Prikazivanje poruke
        } else {
            hallListView.setVisibility(View.VISIBLE); // Prikazivanje ListView
            TextView emptyMessage = findViewById(R.id.emptyHallMessage);
            emptyMessage.setVisibility(View.GONE); // Sakrij poruku
            String[] from = {"name", "seats", "vip_price","love_price","regular_price"};
            int[] to = {R.id.hallNameText, R.id.seatCountText,R.id.vipPriceText, R.id.lovePriceText, R.id.standardPriceText};



            adapter = new SimpleCursorAdapter(this, R.layout.hall_item, cursor, from, to, 0);

            adapter.setViewBinder((view, cursor1, columnIndex) -> {
                if (view.getId() == R.id.seatCountText) {
                    int seats = cursor1.getInt(columnIndex);
                    ((TextView) view).setText("Broj sedišta: " + seats);
                    return true;
                } else if (view.getId() == R.id.vipPriceText) {
                    double vipPrice = cursor1.getDouble(columnIndex);
                    ((TextView) view).setText("VIP: " + vipPrice + " RSD");
                    return true;
                } else if (view.getId() == R.id.lovePriceText) {
                    double lovePrice = cursor1.getDouble(columnIndex);
                    ((TextView) view).setText("Ljubavna: " + lovePrice + " RSD");
                    return true;
                } else if (view.getId() == R.id.standardPriceText) {
                    double standardPrice = cursor1.getDouble(columnIndex);
                    ((TextView) view).setText("Standard: " + standardPrice + " RSD");
                    return true;
                }
                return false;
            });


            hallListView.setAdapter(adapter);
        }
    }

    // Prikaz dijaloga za uređivanje ili brisanje sale
    private void showEditDeleteDialog(long hallId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Izaberite opciju");

        builder.setPositiveButton("Uredi", (dialog, which) -> showEditDialog(hallId));
        builder.setNegativeButton("Obriši", (dialog, which) -> deleteHall(hallId));

        builder.create().show();
    }

    // Prikaz dijaloga za uređivanje sale
    private void showEditDialog(long hallId) {
        Cursor cursor = db.getHallById(hallId);

        if (cursor.moveToFirst()) {
            String currentName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int currentSeats = cursor.getInt(cursor.getColumnIndexOrThrow("seats"));
            double currentVipPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("vip_price"));
            double currentLovePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("love_price"));
            double currentRegularPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("regular_price"));

            cursor.close();

            // Prikaz dijaloga
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_hall, null);
            EditText editName = dialogView.findViewById(R.id.editHallName);
            EditText editSeats = dialogView.findViewById(R.id.editSeatCount);
            EditText editVipPrice = dialogView.findViewById(R.id.editVipPrice);
            EditText editLovePrice = dialogView.findViewById(R.id.editLovePrice);
            EditText editRegularPrice = dialogView.findViewById(R.id.editRegularPrice);

            editName.setText(currentName);
            editSeats.setText(String.valueOf(currentSeats));
            editVipPrice.setText(String.valueOf(currentVipPrice));
            editLovePrice.setText(String.valueOf(currentLovePrice));
            editRegularPrice.setText(String.valueOf(currentRegularPrice));

            new AlertDialog.Builder(this)
                    .setTitle("Izmeni projekciju")
                    .setView(dialogView)
                    .setPositiveButton("Sačuvaj", (dialog, which) -> {
                        String newName = editName.getText().toString();
                        int newSeats = Integer.parseInt(editSeats.getText().toString());
                        double newVipPrice = Double.parseDouble(editVipPrice.getText().toString());
                        double newLovePrice = Double.parseDouble(editLovePrice.getText().toString());
                        double newRegularPrice = Double.parseDouble(editRegularPrice.getText().toString());

                        // Provera duplikata
                        if (!newName.equals(currentName) && db.doesHallExist(newName)) {
                            Toast.makeText(this, "Projekcija sa tim imenom već postoji", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean success = db.updateHall(hallId, newName, newSeats, newVipPrice, newLovePrice, newRegularPrice);

                        if (success) {
                            Toast.makeText(this, "Projekcija uspešno izmenjena", Toast.LENGTH_SHORT).show();
                            loadHalls();

                            // Postavljanje rezultata i zatvaranje aktivnosti
                            Intent resultIntent = new Intent();
                            setResult(RESULT_OK, resultIntent);
                            finish();
                        } else {
                            Toast.makeText(this, "Greška pri izmeni projekcije", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Odustani", null)
                    .create().show();
        }
    }

    // Brisanje sale
    private void deleteHall(long hallId) {
        boolean success = db.deleteHall(hallId);

        if (success) {
            Toast.makeText(this, "Projekcija uspešno obrisana", Toast.LENGTH_SHORT).show();
            loadHalls();

            // Postavljanje rezultata i zatvaranje aktivnosti
            Intent resultIntent = new Intent();
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "Greška pri brisanju projekcije", Toast.LENGTH_SHORT).show();
        }
    }
}
