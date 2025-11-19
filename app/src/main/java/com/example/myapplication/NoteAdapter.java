package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {

    private final List<Note> notes;
    private final MainActivity parentActivity;

    public NoteAdapter(List<Note> notes, MainActivity parentActivity) {
        this.notes = notes;
        this.parentActivity = parentActivity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = inflater.inflate(R.layout.list_item_note, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Note note = notes.get(position);

        holder.idLabel.setText("ID: " + note.getId());
        holder.textLabel.setText("Treść: " + note.getText());


        holder.itemView.setOnClickListener(view -> {
            Toast.makeText(
                    view.getContext(),
                    "Notatka o ID " + note.getId() + " została usunięta",
                    Toast.LENGTH_SHORT
            ).show();

            parentActivity.removeNote(note.getId());
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView idLabel;
        public final TextView textLabel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            idLabel = itemView.findViewById(R.id.noteID);
            textLabel = itemView.findViewById(R.id.noteText);
        }
    }
}
