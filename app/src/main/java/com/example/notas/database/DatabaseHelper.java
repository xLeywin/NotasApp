package com.example.notas.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.notas.feature.Note;

import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "NotasDB";
    private static final int DATABASE_VERSION = 1;

    // User table
    public static final String TABLE_NAME = "usuarios";
    public static final String COL_USER_ID = "id";
    public static final String COL_FULLNAME = "fullname";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    // Note table
    public static final String TABLE_NOTES = "notas";
    public static final String COL_NOTE_ID = "note_id";
    public static final String COL_NOTE_TITLE = "title";
    public static final String COL_NOTE_BODY = "body";
    public static final String COL_NOTE_USER_ID = "user_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create user table
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FULLNAME + " TEXT, " +
                COL_EMAIL + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT)");

        // Create note table
        db.execSQL("CREATE TABLE " + TABLE_NOTES + " (" +
                COL_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOTE_TITLE + " TEXT, " +
                COL_NOTE_BODY + " TEXT NOT NULL, " +
                COL_NOTE_USER_ID + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_NOTE_USER_ID + ") REFERENCES " + TABLE_NAME + "(" + COL_USER_ID + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }


    /* NOTE DATABASE METHODS */
    public long checkUser(String email, String password){
        SQLiteDatabase db = this.getReadableDatabase();

        // Select Id and password
        String query = "SELECT " + COL_USER_ID + ", " + COL_PASSWORD + " FROM " + TABLE_NAME +
                " WHERE " + COL_EMAIL + " = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{email})) {
            if (cursor.moveToFirst()) {
                long userId = cursor.getLong(0); // Index 0 is the id
                String storedHash = cursor.getString(1); // Index 1 is the password
                if (BCrypt.checkpw(password, storedHash)) {
                    return userId;
                }
            }
        }

        return -1;
    }

    public String insertUser(String fullname, String email, String password) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            // Hash the password before storing
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_FULLNAME, fullname);
            values.put(DatabaseHelper.COL_EMAIL, email);
            values.put(DatabaseHelper.COL_PASSWORD, hashedPassword);

            long newRowId = db.insertWithOnConflict( // Insert that throws exceptions
                    DatabaseHelper.TABLE_NAME,
                    null,
                    values,
                    SQLiteDatabase.CONFLICT_ABORT
            );
            if (newRowId == -1) { // Insertion failed
                return "Erro ao salvar os dados";
            }
        } catch (SQLiteConstraintException e) {
            Log.e("APP_ERROR-DatabaseHelper.insertUser (SQLiteConstraintException): ", e.getMessage());
            return "Email já cadastrado."; // Email already signed
        } catch (Exception e) {
            Log.e("APP_ERROR-DatabaseHelper.insertUser: ", e.getMessage());
            return e.getMessage();
        }
        return null;
    }

    /* NOTE DATABASE METHODS */
    public List<Note> getAllNotes(long userId) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COL_NOTE_ID + ", " + COL_NOTE_TITLE +
                " FROM " + TABLE_NOTES +
                " WHERE " + COL_NOTE_USER_ID + " = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)})) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(0);
                String title = cursor.getString(1);
                notes.add(new Note(id, title, null));
            }
        }

        return notes;
    }

    public Note getNoteById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COL_NOTE_ID + ", " + COL_NOTE_TITLE + ", " + COL_NOTE_BODY +
                " FROM " + TABLE_NOTES +
                " WHERE " + COL_NOTE_ID + " = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)})) {
            if (cursor.moveToFirst()) {
                return new Note(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2)
                );
            }
        }

        return null;
    }

    // Try to insert note or return the error as String
    public String insertNote(Note note, long userId) {
        try{
            SQLiteDatabase db = this.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(COL_NOTE_TITLE, note.getTitle());  // Can be null or without title
            values.put(COL_NOTE_BODY, note.getBody());
            values.put(COL_NOTE_USER_ID, userId);

            long newRowId = db.insert(TABLE_NOTES, null, values);
            if (newRowId == -1) {
                return "Erro ao salvar a nota";
            }
        } catch (Exception e) {
            Log.e("APP_ERROR-DatabaseHelper.insertNote: ", e.getMessage());
            return e.getMessage();
        }
        return null;
    }

    // Try to update an existing note or return the error as String
    public String updateNote(Note note) {
        try (SQLiteDatabase db = this.getWritableDatabase()){
            ContentValues values = new ContentValues();
            values.put(COL_NOTE_TITLE, note.getTitle());
            values.put(COL_NOTE_BODY, note.getBody());

            int rows = db.update(TABLE_NOTES, values,
                    COL_NOTE_ID + " = ?",
                    new String[]{String.valueOf(note.getId())});

            if (rows == 0) {
                return "Nota não encontrada";
            }
        } catch (Exception e) {
            Log.e("APP_ERROR-DatabaseHelper.updateNote: ", e.getMessage());
            return e.getMessage();
        }
        return null;
    }

    // Try to delete a note or return the error as String
    public String deleteNote(long id) {
        try (SQLiteDatabase db = this.getWritableDatabase()){
            int rows = db.delete(TABLE_NOTES, COL_NOTE_ID + " = ?",
                    new String[]{String.valueOf(id)});
            if (rows == 0) { // Note does not exist
                return "Nota não encontrada";
            }
        } catch (Exception e) {
            Log.e("APP_ERROR-DatabaseHelper.deleteNote: ", e.getMessage());
            return e.getMessage();
        }
        return null;
    }
}
