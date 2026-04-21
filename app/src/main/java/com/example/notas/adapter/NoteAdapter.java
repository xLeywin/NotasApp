package com.example.notas.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.notas.R;
import com.example.notas.feature.Note;

import java.util.List;

// Adapter responsible for connecting the data (List<Note>) with the RecyclerView
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    // Interface to capture clicks on list items
    public interface OnNoteClickListener {
        void onNoteClick(Note note);
    }

    private final List<Note> notes;
    private final OnNoteClickListener listener;

    public NoteAdapter(List<Note> notes, OnNoteClickListener listener) {
        this.notes = notes;
        this.listener = listener;
    }

    // Creates the view for each item (executed when necessary to create a new item)
    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    // Bind the data with the view (executed for each visible item)
    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);

        // If it does not have a title, it shows "Sem título"
        if (!note.hasTitle()) {
            holder.titleText.setText("Sem título");
        } else {
            holder.titleText.setText(note.getTitle());
        }

        holder.bodyText.setText(note.getBody());
        holder.itemView.setOnClickListener(v -> listener.onNoteClick(note));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    // ViewHolder: stores the view references for each item
    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, bodyText;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.noteTitleText);
            bodyText = itemView.findViewById(R.id.noteBodyText);
        }
    }
}