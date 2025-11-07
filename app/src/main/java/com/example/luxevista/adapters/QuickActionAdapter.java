package com.example.luxevista.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.luxevista.R;
import com.example.luxevista.models.QuickAction;
import java.util.List;

public class QuickActionAdapter extends RecyclerView.Adapter<QuickActionAdapter.ViewHolder> {
    public interface OnActionClickListener {
        void onActionClick(QuickAction action);
    }

    private List<QuickAction> actions;
    private OnActionClickListener listener;

    public QuickActionAdapter(List<QuickAction> actions, OnActionClickListener listener) {
        this.actions = actions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quick_action, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QuickAction action = actions.get(position);
        holder.title.setText(action.getTitle());
        holder.icon.setImageResource(action.getIconResId());
        holder.itemView.setOnClickListener(v -> listener.onActionClick(action));
    }

    @Override
    public int getItemCount() {
        return actions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView title;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.quickActionIcon);
            title = itemView.findViewById(R.id.quickActionTitle);
        }
    }
} 