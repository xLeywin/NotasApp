package com.example.notas.feature;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.notas.R;
import com.example.notas.database.DatabaseHelper;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

public class NoteActivity extends AppCompatActivity {

    private EditText titleInput, bodyInput;
    private DatabaseHelper dbHelper;
    private long noteId = -1; // -1 means new note

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Nova nota"); // Custom title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        titleInput = findViewById(R.id.noteTitleInput);
        bodyInput = findViewById(R.id.noteBodyInput);

        // Create the DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // If a noteId came through the Intent then the user is editing, it should load the note
        noteId = getIntent().getLongExtra("noteId", -1);
        if (noteId != -1) {
            getSupportActionBar().setTitle("Editar nota"); // Change the title

            try {
                Note note = dbHelper.getNoteById(noteId);

                if (note != null) {
                    titleInput.setText(note.getTitle());
                    bodyInput.setText(note.getBody());
                }
            } catch (Exception e) {
                Log.e("APP_ERROR-NoteActivity.onCreate: ", e.getMessage());
                showSnackbar("Erro ao capturar notas. Tente novamente mais tarde.");
            }
        } else {
            getSupportActionBar().setTitle("Nova nota");
        }

        // Save button listener
        findViewById(R.id.saveButton).setOnClickListener(v -> saveNote());

        // Delete button listener
        findViewById(R.id.deleteButton).setOnClickListener(v -> showDeleteDialog());
    }

    private void showDeleteDialog() {
        if (noteId == -1) { // It is a new note so it doesn't have anything to delete
            showSnackbar("Nada para deletar.");
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Excluir nota")
                .setMessage("Tem certeza que deseja excluir esta nota?")
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Excluir", (dialog, which) -> {

                    // Catch error
                    String error = dbHelper.deleteNote(noteId);
                    if (error != null){
                        View rootView = findViewById(android.R.id.content);
                        Snackbar.make(rootView, error, Snackbar.LENGTH_LONG)
                                .show();
                        return;
                    }

                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("noteDeleted", true);
                    setResult(RESULT_OK, resultIntent);
                    finish(); // Return to the list

                })
                .show();
    }

    private void saveNote() {
        String title = titleInput.getText().toString().trim();
        String body = bodyInput.getText().toString().trim();

        if (title.isEmpty() && body.isEmpty()) {
            showSnackbar("A nota está vazia.");
            return;
        }

        // Session search
        long userId = getSharedPreferences("session", MODE_PRIVATE)
                .getLong("userId", -1);

        Note note = new Note(title, body);

        String error;
        if (noteId == -1) {
            error = dbHelper.insertNote(note, userId);
        } else {
            note.setId(noteId);
            error = dbHelper.updateNote(note);
        }

        if (error != null) {
            View rootView = findViewById(android.R.id.content);
            Snackbar.make(rootView, error, Snackbar.LENGTH_LONG)
                    .show();
        } else {
            Intent resultIntent = new Intent();
            resultIntent.putExtra("noteSaved", true);
            setResult(RESULT_OK, resultIntent);
            finish(); // Return to list after saving
        }
    }

    // Detects the return button click
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void showSnackbar(String text) {
        View rootView = findViewById(android.R.id.content);
        Snackbar.make(rootView, text, Snackbar.LENGTH_LONG)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}