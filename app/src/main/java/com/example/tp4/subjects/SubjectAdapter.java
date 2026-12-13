package com.example.tp4.subjects;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp4.R;
import com.example.tp4.model.Matiere;

import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolder> {

    private List<Matiere> subjects;
    private OnItemClickListener listener;
    private OnItemLongClickListener longClickListener;

    private final int[] colorResIds = {
            R.color.home_card_blue,
            R.color.home_card_pink,
            R.color.home_card_green,
            R.color.home_card_orange
    };

    public interface OnItemClickListener {
        void onItemClick(Matiere matiere);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Matiere matiere);
    }

    public SubjectAdapter(List<Matiere> subjects, OnItemClickListener listener) {
        this.subjects = subjects;
        this.listener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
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

        holder.tvNumber.setText(String.valueOf(position + 1));

        holder.tvName.setText(matiere.getNom());

        String code = matiere.getCode() != null ? matiere.getCode() : "";
        String teacher = matiere.getEnseignant() != null && !matiere.getEnseignant().isEmpty() 
                ? matiere.getEnseignant() 
                : holder.itemView.getContext().getString(R.string.enseignant_non_renseign);
        
        String subtitle;
        if (!code.isEmpty() && !teacher.isEmpty()) {
            subtitle = code + " · " + teacher;
        } else if (!code.isEmpty()) {
            subtitle = code;
        } else {
            subtitle = teacher;
        }
        holder.tvSubtitle.setText(subtitle);

        if (holder.cardView != null) {
            int color = ContextCompat.getColor(
                    holder.itemView.getContext(),
                    colorResIds[position % colorResIds.length]
            );
            holder.cardView.setCardBackgroundColor(color);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(matiere);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(matiere);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvName, tvSubtitle;
        CardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tvItemSubjectNumber);
            tvName = itemView.findViewById(R.id.tvItemSubjectName);
            tvSubtitle = itemView.findViewById(R.id.tvItemSubjectSubtitle);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}
