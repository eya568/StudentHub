package com.example.tp4;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolder> {

    private List<Matiere> subjects;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Matiere matiere);
    }

    public SubjectAdapter(List<Matiere> subjects, OnItemClickListener listener) {
        this.subjects = subjects;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Matiere matiere = subjects.get(position);
        holder.tvName.setText(matiere.getNom());
        holder.tvCode.setText(holder.itemView.getContext().getString(R.string.code) + ": " + matiere.getCode());

        String teacher = matiere.getEnseignant();
        if (teacher == null || teacher.isEmpty()) {
            holder.tvTeacher.setText(R.string.enseignant_non_renseign);
        } else {
            holder.tvTeacher.setText(holder.itemView.getContext().getString(R.string.enseignant) + ": " + teacher);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(matiere);
            }
        });
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCode, tvTeacher;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemSubjectName);
            tvCode = itemView.findViewById(R.id.tvItemSubjectCode);
            tvTeacher = itemView.findViewById(R.id.tvItemSubjectTeacher);

        }
    }
}