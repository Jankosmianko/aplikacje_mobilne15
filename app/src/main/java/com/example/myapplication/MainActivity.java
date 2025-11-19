package com.example.myapplication;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.LinkedList;
import java.util.List;


public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private EditText inputField;
    private Button addButton;
    private RecyclerView recyclerView;
    private NoteAdapter noteAdapter;
    private List<Note> notes;
    private TextView placeholderText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        databaseHelper = new DatabaseHelper(this);
        inputField = findViewById(R.id.noteInput);
        addButton = findViewById(R.id.saveButton);
        recyclerView = findViewById(R.id.notesRecyclerView);
        placeholderText = findViewById(R.id.emptyMessage);

        notes = new LinkedList<>();
        noteAdapter = new NoteAdapter(notes, this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(noteAdapter);


        addButton.setOnClickListener(view -> saveNote());

        refreshNotes();
    }


    private void saveNote() {
        String content = inputField.getText().toString().trim();
        if (content.length() == 0) return;

        SQLiteDatabase writableDb = databaseHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_CONTENT, content);

        writableDb.insert(DatabaseHelper.TABLE_NOTES, null, cv);
        writableDb.close();

        inputField.setText("");
        refreshNotes();
    }


    private void refreshNotes() {
        notes.clear();
        SQLiteDatabase readableDb = databaseHelper.getReadableDatabase();

        Cursor c = readableDb.query(
                DatabaseHelper.TABLE_NOTES,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COL_ID + " DESC"
        );

        while (c.moveToNext()) {
            long noteId = c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
            String noteText = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_CONTENT));
            notes.add(new Note(noteId, noteText));
        }

        c.close();
        readableDb.close();

        noteAdapter.notifyDataSetChanged();
        toggleEmptyState();
    }


    private void toggleEmptyState() {
        if (notes.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            placeholderText.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            placeholderText.setVisibility(View.GONE);
        }
    }


    public void removeNote(long noteId) {
        SQLiteDatabase writableDb = databaseHelper.getWritableDatabase();
        writableDb.delete(
                DatabaseHelper.TABLE_NOTES,
                DatabaseHelper.COL_ID + " = ?",
                new String[]{String.valueOf(noteId)}
        );
        writableDb.close();

        refreshNotes();
    }
}