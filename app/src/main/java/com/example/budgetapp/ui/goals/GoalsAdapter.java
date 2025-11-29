package com.example.budgetapp.ui.goals;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetapp.R;
import com.example.budgetapp.data.model.GoalEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GoalsAdapter extends RecyclerView.Adapter<GoalsAdapter.GoalViewHolder> {

    public interface OnGoalClickListener {
        void onGoalClick(GoalEntity goal);
    }

    public interface OnGoalLongClickListener {
        void onGoalLongClick(GoalEntity goal);
    }

    private final List<GoalEntity> items = new ArrayList<>();
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    private final OnGoalClickListener clickListener;
    private final OnGoalLongClickListener longClickListener;

    public GoalsAdapter(OnGoalClickListener listener) {
        this(listener, null);
    }

    public GoalsAdapter(OnGoalClickListener clickListener,
                        OnGoalLongClickListener longClickListener) {
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    public void setItems(List<GoalEntity> goals) {
        items.clear();
        if (goals != null) items.addAll(goals);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_goal, parent, false);
        return new GoalViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
        GoalEntity g = items.get(position);

        holder.tvGoalName.setText(g.name);

        double saved = g.savedAmount != 0 ? g.savedAmount : 0;
        double target = g.targetAmount != 0 ? g.targetAmount : 0;

        int progress = 0;
        if (target > 0) {
            progress = (int) Math.min(100,
                    Math.round(saved / target * 100));
        }
        holder.progressGoal.setProgress(progress);

        String amounts = target > 0
                ? String.format(Locale.getDefault(),
                "%.2f / %.2f ( %d%% )", saved, target, progress)
                : String.format(Locale.getDefault(),
                "%.2f / %.2f", saved, target);
        holder.tvGoalAmounts.setText(amounts);

        if (g.deadline != null) {
            holder.tvGoalDeadline.setText("До: " + dateFormat.format(g.deadline));
        } else {
            holder.tvGoalDeadline.setText("Без дедлайна");
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onGoalClick(g);
            }
        });

        if (longClickListener != null) {
            holder.itemView.setOnLongClickListener(v -> {
                longClickListener.onGoalLongClick(g);
                return true;
            });
        } else {
            holder.itemView.setOnLongClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class GoalViewHolder extends RecyclerView.ViewHolder {
        TextView tvGoalName, tvGoalAmounts, tvGoalDeadline;
        ProgressBar progressGoal;

        public GoalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGoalName = itemView.findViewById(R.id.tvGoalName);
            tvGoalAmounts = itemView.findViewById(R.id.tvGoalAmounts);
            tvGoalDeadline = itemView.findViewById(R.id.tvGoalDeadline);
            progressGoal = itemView.findViewById(R.id.progressGoal);
        }
    }
}
