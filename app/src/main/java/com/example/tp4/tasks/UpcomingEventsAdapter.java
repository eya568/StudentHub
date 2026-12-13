package com.example.tp4.tasks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp4.R;
import com.example.tp4.model.Task;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UpcomingEventsAdapter extends RecyclerView.Adapter<UpcomingEventsAdapter.EventViewHolder> {

    public interface OnEventClickListener {
        void onEventClick(Task task);
    }

    public interface OnEventLongClickListener {
        void onEventLongClick(Task task);
    }

    private final List<Task> tasks;
    private final OnEventClickListener listener;
    private OnEventLongClickListener longClickListener;

    public UpcomingEventsAdapter(List<Task> tasks, OnEventClickListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    public void setOnEventLongClickListener(OnEventLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_upcoming_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());

        String dueDateStr = task.getDueDate();
        String dayNum = "01";
        String formattedDatePart = "";

        if (dueDateStr != null && !dueDateStr.trim().isEmpty()) {
            String[] formats = new String[]{"yyyy-MM-dd", "dd/MM/yyyy", "yyyy/MM/dd"};
            Date parsedDate = null;
            for (String format : formats) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());
                    sdf.setLenient(false);
                    parsedDate = sdf.parse(dueDateStr.trim());
                    if (parsedDate != null) break;
                } catch (ParseException ignored) {
                }
            }

            if (parsedDate != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(parsedDate);
                int day = cal.get(Calendar.DAY_OF_MONTH);
                dayNum = String.format(Locale.getDefault(), "%02d", day);

                SimpleDateFormat monthFormat = new SimpleDateFormat("d MMM", Locale.getDefault());
                formattedDatePart = monthFormat.format(parsedDate);
            } else {
                formattedDatePart = dueDateStr;
            }
        }

        holder.tvDayBadge.setText(dayNum);

        StringBuilder subtitle = new StringBuilder();
        if (!formattedDatePart.isEmpty()) {
            subtitle.append(formattedDatePart);
        }

        if (task.getSubjectName() != null && !task.getSubjectName().isEmpty()) {
            if (subtitle.length() > 0) subtitle.append(" · ");
            subtitle.append(task.getSubjectName());
        } else if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            if (subtitle.length() > 0) subtitle.append(" · ");
            subtitle.append(task.getDescription());
        }

        holder.tvSubtitle.setText(subtitle.toString());

        int[] cardColors = {
                R.color.home_card_green,
                R.color.home_card_blue,
                R.color.home_card_pink,
                R.color.home_card_orange
        };

        int colorResId = cardColors[position % cardColors.length];
        String subject = task.getSubjectName() != null ? task.getSubjectName().toLowerCase() : "";

        if (subject.contains("math")) {
            colorResId = R.color.home_card_green;
        } else if (subject.contains("physique") || subject.contains("phys")) {
            colorResId = R.color.home_card_blue;
        } else if (subject.contains("anglais") || subject.contains("lang")) {
            colorResId = R.color.home_card_pink;
        } else if (subject.contains("info")) {
            colorResId = R.color.home_card_orange;
        }

        holder.tvDayBadge.setBackgroundTintList(
                ContextCompat.getColorStateList(holder.itemView.getContext(), colorResId)
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEventClick(task);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onEventLongClick(task);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayBadge, tvTitle, tvSubtitle;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayBadge = itemView.findViewById(R.id.tvDayBadge);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvSubtitle = itemView.findViewById(R.id.tvTaskSubtitle);
        }
    }
}
