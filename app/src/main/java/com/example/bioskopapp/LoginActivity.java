package com.example.bioskopapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.bioskopapp.DatabaseHelper;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);


        DatabaseHelper db = new DatabaseHelper(this);
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();

            if (db.isAdmin(email, password)) {
                // Ako je Admin
                Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                startActivity(intent);
            } else {
                // Ako je User
                User user = db.getUser(email, password);
                if (user != null) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt("userId",user.getId());
                    editor.putString("name", user.getName());
                    editor.putString("surname", user.getSurname());
                    editor.apply();
                    Intent intent = new Intent(LoginActivity.this, UserActivity.class);
//                    intent.putExtra("userId", user.getId());
//                    intent.putExtra("name", user.getName());
//                    intent.putExtra("surname", user.getSurname());
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Neispravni podaci za prijavu", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
