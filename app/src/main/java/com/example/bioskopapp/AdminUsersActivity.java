package com.example.bioskopapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdminUsersActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private ListView usersListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);

        db = new DatabaseHelper(this);
        usersListView = findViewById(R.id.usersListView);

        loadUsers();
    }

    private void loadUsers() {
        Cursor cursor = db.getAllUsers();
        if (cursor != null && cursor.getCount() > 0) {
            String[] from = {"name", "surname", "email", "phone", "username"};
            int[] to = {R.id.userNameText, R.id.userSurnameText, R.id.userEmailText, R.id.userPhoneText, R.id.userUsernameText};

            SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                    this,
                    R.layout.user_list_item, // Custom layout za jednog korisnika
                    cursor,
                    from,
                    to,
                    0
            );
            usersListView.setAdapter(adapter);
        } else {
            Toast.makeText(this, "Nema registrovanih korisnika.", Toast.LENGTH_SHORT).show();
        }
    }
}
