package com.example.notas;

import android.content.Intent;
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

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText fullnameInputText, emailInputText, passwordInputText2, passwordInputText3;
    private TextView errorText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        fullnameInputText = findViewById(R.id.fullnameInputText);
        emailInputText = findViewById(R.id.emailInputText2);
        passwordInputText2 = findViewById(R.id.passwordInputText2);
        passwordInputText3 = findViewById(R.id.passwordInputText3);
        errorText = findViewById(R.id.errorText);

        // Set the event listener to the register button
        findViewById(R.id.registerButton).setOnClickListener(v -> {
            String fullName  = fullnameInputText.getText().toString().trim();
            String email = emailInputText.getText().toString().trim();
            String password = passwordInputText2.getText().toString();
            String passwordConfirm = passwordInputText3.getText().toString();

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || passwordConfirm.isEmpty()) {
                errorText.setText("Preencha todos os campos.");
                return;
            }

            if (!password.equals(passwordConfirm)) {
                errorText.setText("As senhas não coincidem.");
                return;
            }


            try (DatabaseHelper dbHelper = new DatabaseHelper(this)){
                String error = dbHelper.insertUser(fullName, email, password);

                // Catch insertUser error
                if(error != null){
                    showSnackbar(error);
                    return;
                }

                showSnackbar("Conta criada com sucesso!");

                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                intent.putExtra("successMessage", "Conta criada com sucesso!"); // Will pass the message to the login screen
                startActivity(intent);
                finish();
            } catch (Exception e) {
                Log.e("APP_ERROR-RegisterActivity.onCreate: ", e.getMessage());
                showSnackbar("Erro interno do banco de dados.");
            }
        });
    }

    public void showSnackbar(String text) {
        View rootView = findViewById(android.R.id.content);
        Snackbar.make(rootView, text, Snackbar.LENGTH_LONG)
                .show();
    }
}
