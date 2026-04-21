package com.example.notas;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.notas.database.DatabaseHelper;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText emailInputText, passwordInputText;
    private TextView errorText;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            return insets;
        });

        // Get the current user session
        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        long loggedUserId  = prefs.getLong("userId", -1);

        if (loggedUserId  != -1) {
            // User is already logged in
            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
            finish();
            return; // Skip all the following processes
        }

        emailInputText = findViewById(R.id.emailInputText);
        passwordInputText = findViewById(R.id.passwordInputText);
        errorText = findViewById(R.id.errorText2);

        // Get the success message from register screen
        String message = getIntent().getStringExtra("successMessage");
        if (message != null) {
            showSnackbar(message);
        }

        // Create the DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Set the event listener to the login button
        findViewById(R.id.loginButton).setOnClickListener(v -> {
            try {
                String email = emailInputText.getText().toString().trim();
                String password = passwordInputText.getText().toString();

                long userId = dbHelper.checkUser(email, password);
                if (userId != -1) {
                    // Saves the userId in the session
                    getSharedPreferences("session", MODE_PRIVATE)
                            .edit()
                            .putLong("userId", userId)
                            .apply();

                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish(); // Blocks the user from returning to the login screen
                } else {
                    errorText.setText("Email ou senha incorretos.");
                }
            } catch (Exception e) {
                Log.e("APP_ERROR-LoginActivity.onCreate: ", e.getMessage());

                View rootView = findViewById(android.R.id.content);
                Snackbar.make(rootView, "Erro interno. Tente novamente mais tarde.", Snackbar.LENGTH_LONG)
                        .show();
            }
        });

        // Set the event listener to the register button
        findViewById(R.id.registerTextView).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    public void showSnackbar(String text) {
        View rootView = findViewById(android.R.id.content);
        Snackbar.make(rootView, text, Snackbar.LENGTH_LONG)
                .show();
    }
}