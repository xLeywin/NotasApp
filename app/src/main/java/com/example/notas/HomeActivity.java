package com.example.notas;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.notas.database.DatabaseHelper;
import com.example.notas.feature.Note;
import com.example.notas.adapter.NoteAdapter;
import com.example.notas.feature.NoteActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView; // View that will show all notes
    private NoteAdapter adapter;
    private ActivityResultLauncher<Intent> noteLauncher; // Open another screen and receive feedback when it closes
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Logout button and the dialog
        toolbar.setNavigationOnClickListener(v -> {
            showLogoutDialog();
        });

        // RecyclerView
        recyclerView = findViewById(R.id.notesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        );

        // ActivityResultLauncher
        noteLauncher = registerForActivityResult( // Wait for the result of the other screen then show the snackbar
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        boolean deleted = result.getData().getBooleanExtra("noteDeleted", false);
                        boolean saved = result.getData().getBooleanExtra("noteSaved", false);

                        if (deleted) { // Reload page if an item is deleted
                            showSnackbar("Nota excluída.");
                            loadNotes();
                        } else if (saved) { // Reload page if an item is saved
                            showSnackbar("Nota salva.");
                            loadNotes();
                        }
                    }
                }
        );

        // Floating button listener
        findViewById(R.id.fab).setOnClickListener(v -> {
            Intent intent = new Intent(this, NoteActivity.class);
            noteLauncher.launch(intent);
        });

        // Create the DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Load all notes
        loadNotes();
    }

    private void loadNotes() {
        long userId = getSharedPreferences("session", MODE_PRIVATE)
                .getLong("userId", -1);

        if (userId == -1) { // Check session
            showSnackbar("Erro de sessão. Faça login novamente.");
            return;
        }

        try{
            List<Note> notes = dbHelper.getAllNotes(userId); // Just id and title with no body

            adapter = new NoteAdapter(notes, note -> {
                Intent intent = new Intent(this, NoteActivity.class);
                intent.putExtra("noteId", note.getId());
                noteLauncher.launch(intent);
            });

            recyclerView.setAdapter(adapter);
        } catch (Exception e) {
            Log.e("APP_ERROR-HomeActivity.loadNotes: ", e.getMessage());
            showSnackbar("Erro ao pegar notas. Tente novamente mais tarde.");
        }
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Sair da conta")
                .setMessage("Tem certeza que deseja sair da conta?")
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Sair", (dialog, which) -> {
                    getSharedPreferences("session", MODE_PRIVATE) // Clear session
                            .edit()
                            .clear()
                            .apply();

                    startActivity(new Intent(this, LoginActivity.class));
                    finish(); // Blocks the user from returning to the home screen

                })
                .show();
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