package com.peernotesexchange.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.peernotesexchange.R;
import com.peernotesexchange.databinding.ItemNoteBinding;
import com.peernotesexchange.models.Note;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    public interface OnNoteActionListener {
        void onDeleteNote(Note note);
        int getCurrentUserId();
    }

    private Context context;
    private List<Note> notes = new ArrayList<>();
    private OnNoteActionListener listener;

    public NotesAdapter(Context context, OnNoteActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNoteBinding binding = ItemNoteBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new NoteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(notes.get(position));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    class NoteViewHolder extends RecyclerView.ViewHolder {
        private final ItemNoteBinding binding;

        NoteViewHolder(ItemNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Note note) {
            binding.tvNoteTitle.setText(note.getTitle());
            binding.tvUploaderName.setText("By " + note.getUploaderName());
            binding.tvUploadDate.setText(note.getUploadDate());

            if (note.getDescription() != null && !note.getDescription().isEmpty()) {
                binding.tvDescription.setText(note.getDescription());
                binding.tvDescription.setVisibility(View.VISIBLE);
            } else {
                binding.tvDescription.setVisibility(View.GONE);
            }

            if ("pdf".equals(note.getFileType())) {
                binding.ivFileTypeIcon.setImageResource(R.drawable.ic_pdf);
                binding.tvFileTypeBadge.setText("PDF");
                binding.tvFileTypeBadge.setBackgroundResource(R.drawable.bg_badge_pdf);
            } else {
                binding.ivFileTypeIcon.setImageResource(R.drawable.ic_image);
                binding.tvFileTypeBadge.setText("IMG");
                binding.tvFileTypeBadge.setBackgroundResource(R.drawable.bg_badge_image);
            }

            // Show delete only for own notes
            if (note.getUserId() == listener.getCurrentUserId()) {
                binding.btnDelete.setVisibility(View.VISIBLE);
                binding.btnDelete.setOnClickListener(v -> listener.onDeleteNote(note));
            } else {
                binding.btnDelete.setVisibility(View.GONE);
            }

            binding.btnView.setOnClickListener(v -> openFile(note));

            binding.getRoot().setOnClickListener(v -> openFile(note));
        }

        private void openFile(Note note) {
            File file = new File(note.getFilePath());
            if (!file.exists()) {
                android.widget.Toast.makeText(context, "File not found", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            Uri fileUri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".fileprovider", file);

            String mimeType = "pdf".equals(note.getFileType()) ? "application/pdf" : "image/*";

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(fileUri, mimeType);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            try {
                context.startActivity(Intent.createChooser(intent, "Open with"));
            } catch (Exception e) {
                android.widget.Toast.makeText(context,
                        "No app available to open this file", android.widget.Toast.LENGTH_SHORT).show();
            }
        }
    }
}
