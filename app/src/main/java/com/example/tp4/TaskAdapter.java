package com.example.tp4;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {


    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    private final List<Task> tasks;
    private final OnTaskClickListener listener;

    public TaskAdapter(List<Task> tasks, OnTaskClickListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvSubject.setText(task.getSubjectName());
        holder.tvDueDate.setText(task.getDueDate());
        holder.tvPriority.setText(ValidationUtils.getLocalizedPriority(holder.itemView.getContext(), task.getPriority()));
        holder.tvStatus.setText(ValidationUtils.getLocalizedStatus(holder.itemView.getContext(), task.getStatus()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }


    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvDueDate, tvPriority, tvStatus;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle    = itemView.findViewById(R.id.tvTaskTitle);
            tvSubject  = itemView.findViewById(R.id.tvTaskSubject);
            tvDueDate  = itemView.findViewById(R.id.tvTaskDueDate);
            tvPriority = itemView.findViewById(R.id.tvTaskPriority);
            tvStatus   = itemView.findViewById(R.id.tvTaskStatus);
        }
    }
}