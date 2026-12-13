package com.example.tp4.tasks;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp4.R;
import com.example.tp4.model.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public interface OnTaskLongClickListener {
        void onTaskLongClick(Task task);
    }

    public interface OnTaskStatusChangedListener {
        void onStatusChanged(Task task, boolean isCompleted);
    }

    private final List<Task> tasks;
    private final OnTaskClickListener listener;
    private OnTaskLongClickListener longClickListener;
    private OnTaskStatusChangedListener statusChangedListener;

    public TaskAdapter(List<Task> tasks, OnTaskClickListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    public void setOnTaskLongClickListener(OnTaskLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setOnTaskStatusChangedListener(OnTaskStatusChangedListener statusChangedListener) {
        this.statusChangedListener = statusChangedListener;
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

        StringBuilder subtitle = new StringBuilder();
        if (task.getSubjectName() != null && !task.getSubjectName().isEmpty()) {
            subtitle.append(task.getSubjectName());
        }
        if (task.getDueDate() != null && !task.getDueDate().isEmpty()) {
            if (subtitle.length() > 0) subtitle.append(" · ");
            subtitle.append(task.getDueDate());
        }
        if (task.getPriority() != null && !task.getPriority().isEmpty()) {
            if (subtitle.length() > 0) subtitle.append(" · ");
            subtitle.append(task.getPriority());
        }

        holder.tvSubtitle.setText(subtitle.toString());

        boolean isCompleted = task.isCompleted();
        boolean isInProgress = task.isInProgress();

        if (holder.tvTaskStatusChip != null) {
            if (isInProgress) {
                holder.tvTaskStatusChip.setVisibility(View.VISIBLE);
                holder.tvTaskStatusChip.setText(R.string.status_in_progress);
                holder.tvTaskStatusChip.setBackgroundResource(R.drawable.bg_progress_blue);
                holder.tvTaskStatusChip.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_brown));
            } else {
                holder.tvTaskStatusChip.setVisibility(View.GONE);
            }
        }

        if (isCompleted) {
            holder.ivCheckbox.setImageResource(R.drawable.ic_circle_checked);
            holder.ivCheckbox.setImageTintList(null);

            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_hint));
        } else {
            holder.ivCheckbox.setImageResource(R.drawable.ic_circle_outline);
            holder.ivCheckbox.setImageTintList(ContextCompat.getColorStateList(holder.itemView.getContext(), R.color.primary_brown));
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_dark));
        }

        int[] cardColors = {
                R.color.home_card_orange,
                R.color.home_card_blue,
                R.color.home_card_pink,
                R.color.home_card_green
        };

        int colorResId = cardColors[position % cardColors.length];
        String subject = task.getSubjectName() != null ? task.getSubjectName().toLowerCase() : "";

        if (subject.contains("math")) {
            colorResId = R.color.home_card_orange;
        } else if (subject.contains("physique")) {
            colorResId = R.color.home_card_blue;
        } else if (subject.contains("anglais")) {
            colorResId = R.color.home_card_pink;
        } else if (subject.contains("info")) {
            colorResId = R.color.home_card_green;
        }

        if (isCompleted) {
            colorResId = R.color.task_bg_default;
        }

        holder.itemView.setBackgroundTintList(
                ContextCompat.getColorStateList(holder.itemView.getContext(), colorResId)
        );

        holder.ivCheckbox.setOnClickListener(v -> {
            boolean currentCompleted = task.isCompleted();
            String newStatus = currentCompleted ? holder.itemView.getContext().getString(R.string.status_todo) : holder.itemView.getContext().getString(R.string.status_done);
            task.setStatus(newStatus);

            if (statusChangedListener != null) {
                statusChangedListener.onStatusChanged(task, !currentCompleted);
            }
            notifyItemChanged(position);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onTaskLongClick(task);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle, tvTaskStatusChip;
        ImageView ivCheckbox;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvSubtitle = itemView.findViewById(R.id.tvTaskSubtitle);
            tvTaskStatusChip = itemView.findViewById(R.id.tvTaskStatusChip);
            ivCheckbox = itemView.findViewById(R.id.ivTaskCheckbox);
        }
    }
}
