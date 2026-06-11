package com.example.aolmobileprogramming;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private static final String USERNAME = "ranger";
    private static final String PASSWORD = "forestrecon";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText editUsername = findViewById(R.id.editUsername);
        EditText editPassword = findViewById(R.id.editPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {

            String username = editUsername.getText().toString().trim();
            String password = editPassword.getText().toString().trim();

            if (USERNAME.equals(username) &&
                    PASSWORD.equals(password)) {

                startActivity(
                        new Intent(this, MainActivity.class)
                );

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Invalid username or password",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}