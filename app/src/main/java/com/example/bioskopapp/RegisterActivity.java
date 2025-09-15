package com.example.bioskopapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        DatabaseHelper db = new DatabaseHelper(this);

        EditText etName = findViewById(R.id.etName);
        EditText etSurname = findViewById(R.id.etSurname);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etPhone = findViewById(R.id.etPhone);
        EditText etUsername = findViewById(R.id.etUsername);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String surname = etSurname.getText().toString();
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();
            String phone = etPhone.getText().toString();
            String username = etUsername.getText().toString();


            if (name.isEmpty() || surname.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty() || username.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Popunite sva polja", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.doesUsernameExist(username)) {
                Toast.makeText(RegisterActivity.this, "Korisničko ime već postoji", Toast.LENGTH_SHORT).show();
                return;
            }


            boolean success = db.insertUser(name, surname, email, password, phone, username);
            if (success) {
                Toast.makeText(RegisterActivity.this, "Registracija uspešna", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(RegisterActivity.this, "Greška pri registraciji", Toast.LENGTH_SHORT).show();
            }

//            if (!name.isEmpty() && !surname.isEmpty() && !email.isEmpty() && !password.isEmpty() && !phone.isEmpty() && !username.isEmpty()) {
//                boolean success = db.insertUser(name, surname, email, password, phone, username);
//                if (success) {
//                    Toast.makeText(RegisterActivity.this, "Registracija uspešna", Toast.LENGTH_SHORT).show();
//                    finish();
//                } else {
//                    Toast.makeText(RegisterActivity.this, "Greška pri registraciji", Toast.LENGTH_SHORT).show();
//                }
//            } else {
//                Toast.makeText(RegisterActivity.this, "Popunite sva polja", Toast.LENGTH_SHORT).show();
//            }
        });
    }
}
