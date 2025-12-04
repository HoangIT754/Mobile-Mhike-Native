package com.example.mhikenative.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhikenative.R;
import com.example.mhikenative.model.Observation;

import java.util.List;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObsViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Observation obs);
        void onItemLongClick(Observation obs);
    }

    private List<Observation> observations;
    private OnItemClickListener listener;

    public ObservationAdapter(List<Observation> observations, OnItemClickListener listener) {
        this.observations = observations;
        this.listener = listener;
    }

    public void setData(List<Observation> newList) {
        this.observations = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ObsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_observation, parent, false);
        return new ObsViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ObsViewHolder holder, int position) {
        Observation obs = observations.get(position);
        holder.txtObsText.setText(obs.getText());
        holder.txtObsTime.setText(obs.getTime());
        holder.txtObsComments.setText(obs.getComments());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(obs);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onItemLongClick(obs);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return observations == null ? 0 : observations.size();
    }

    static class ObsViewHolder extends RecyclerView.ViewHolder {

        TextView txtObsText, txtObsTime, txtObsComments;

        public ObsViewHolder(@NonNull View itemView) {
            super(itemView);
            txtObsText = itemView.findViewById(R.id.txtObsText);
            txtObsTime = itemView.findViewById(R.id.txtObsTime);
            txtObsComments = itemView.findViewById(R.id.txtObsComments);
        }
    }
}
