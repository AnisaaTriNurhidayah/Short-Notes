package com.zypher.shortnotes;


import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    LinearLayout notesContainer;


    private static final String PREFS_NAME = "NotesPrefs";
    private static final String KEY_NOTES_COUNT ="NotesCount";
    private List<Notes> notesList;
    private String content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        notesContainer = findViewById(R.id.notesContainer);

        Button saveButton = findViewById(R.id.saveButton);

        notesList = new ArrayList<>();

        saveButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                saveNotes();
            }
        });

        loadNotesFromPreferences();
        displayNotes();
    }

    private void displayNotes() {
        for (Notes notes : notesList) {
            createNotesView(notes);
        }
    }

    private void loadNotesFromPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int notesCount = sharedPreferences.getInt(KEY_NOTES_COUNT, 0);

        for (int i = 0; i < notesCount; i++){
            String title = sharedPreferences.getString("notes_title_" + i, "");

            Notes notes = new Notes();
            notes.setTitle(title);
            notes.setContent(content);

        notesList.add(notes);

        }
    }

    private void saveNotes() {
        EditText titleEditText = findViewById(R.id.titleEditText);
        EditText contentEditText = findViewById(R.id.contentEditText);

        String title = titleEditText.getText().toString();
        String content = contentEditText.getText().toString();

        if (!title.isEmpty() || !content.isEmpty()) {
            Notes notes = new Notes();
            notes.setTitle(title);
            notes.setContent(content);

            notesList.add(notes);
            saveNotesToPreferences();

            createNotesView(notes);
            clearInputFields();
        }
    }

    private void clearInputFields() {
        EditText titleEditText = findViewById(R.id.titleEditText);
        EditText contentEditText = findViewById(R.id.contentEditText);

        titleEditText.getText().clear();
        contentEditText.getText().clear();
    }

    private void createNotesView(final Notes notes) {
        View notesView = getLayoutInflater().inflate(R.layout.notes_item, null);
        TextView titleTextView = notesView.findViewById(R.id.titleTextView);
        TextView contentTextView = notesView.findViewById(R.id.contentTextView);

        titleTextView.setText(notes.getTitle());
        contentTextView.setText(notes.getContent());

        notesView.setOnLongClickListener(new View.OnLongClickListener(){

            @Override
            public boolean onLongClick(View v) {
                showDeleteDialog(notes);
                return true;
            }
        });

        notesContainer.addView(notesView);
    }

    private void showDeleteDialog(Notes notes) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete this note.");
        builder.setMessage("Are you sure want to delete this note?");
        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteNotesAndRefresh(notes);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void deleteNotesAndRefresh(Notes notes) {
        notesList.remove(notes);
        saveNotesToPreferences();
        refreshNotesViews();
    }

    private void refreshNotesViews() {
        notesContainer.removeAllViews();
        displayNotes();
    }

    private void saveNotesToPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putInt(KEY_NOTES_COUNT, notesList.size());
        for (int i = 0; i < notesList.size(); i ++){
            Notes notes = notesList.get(i);
            editor.putString("notes_title_" + i, notes.getTitle());
            editor.putString("note_content_" + i, notes.getContent());
        }
        editor.apply();
    }
}