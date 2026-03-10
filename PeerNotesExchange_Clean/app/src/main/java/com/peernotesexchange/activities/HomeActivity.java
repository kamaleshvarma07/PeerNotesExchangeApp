package com.peernotesexchange.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.peernotesexchange.R;
import com.peernotesexchange.adapters.NotesAdapter;
import com.peernotesexchange.database.DatabaseHelper;
import com.peernotesexchange.database.SessionManager;
import com.peernotesexchange.databinding.ActivityHomeBinding;
import com.peernotesexchange.models.Note;

import java.util.List;

public class HomeActivity extends AppCompatActivity implements NotesAdapter.OnNoteActionListener {

    private ActivityHomeBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private NotesAdapter adapter;
    private boolean showAllNotes = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        setupUI();
        setupRecyclerView();
        loadNotes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void setupUI() {
        String userName = sessionManager.getUserName();
        String firstName = userName.contains(" ") ? userName.split(" ")[0] : userName;
        binding.tvWelcome.setText("Hello, " + firstName + "! 👋");
        binding.tvUserInitial.setText(String.valueOf(userName.charAt(0)).toUpperCase());

        binding.fabUpload.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, UploadActivity.class)));

        binding.btnLogout.setOnClickListener(v -> showLogoutDialog());

        binding.chipAll.setOnClickListener(v -> {
            showAllNotes = true;
            loadNotes();
        });

        binding.chipMine.setOnClickListener(v -> {
            showAllNotes = false;
            loadNotes();
        });
    }

    private void setupRecyclerView() {
        adapter = new NotesAdapter(this, this);
        binding.rvNotes.setLayoutManager(new LinearLayoutManager(this));
        binding.rvNotes.setAdapter(adapter);
    }

    private void loadNotes() {
        List<Note> notes;
        if (showAllNotes) {
            notes = dbHelper.getAllNotes();
        } else {
            notes = dbHelper.getNotesByUser(sessionManager.getUserId());
        }

        int totalNotes = dbHelper.getNotesCount();
        int myNotes = dbHelper.getUserNotesCount(sessionManager.getUserId());
        binding.tvTotalNotes.setText(String.valueOf(totalNotes));
        binding.tvMyNotes.setText(String.valueOf(myNotes));

        if (notes.isEmpty()) {
            binding.rvNotes.setVisibility(View.GONE);
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.tvEmptyMessage.setText(showAllNotes ?
                    "No notes available yet.\nBe the first to upload!" :
                    "You haven't uploaded any notes yet.");
        } else {
            binding.rvNotes.setVisibility(View.VISIBLE);
            binding.layoutEmpty.setVisibility(View.GONE);
            adapter.setNotes(notes);
        }
    }

    @Override
    public void onDeleteNote(Note note) {
        new AlertDialog.Builder(this, R.style.AlertDialogTheme)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete \"" + note.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteNote(note.getId())) {
                        loadNotes();
                        com.google.android.material.snackbar.Snackbar
                                .make(binding.getRoot(), "Note deleted", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT)
                                .show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getCurrentUserId() {
        return sessionManager.getUserId();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this, R.style.AlertDialogTheme)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
