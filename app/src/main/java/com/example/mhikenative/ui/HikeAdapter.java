package com.example.mhikenative.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhikenative.R;
import com.example.mhikenative.model.Hike;

import java.util.List;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Hike hike);
        void onItemLongClick(Hike hike);
    }

    private List<Hike> hikes;
    private OnItemClickListener listener;

    public HikeAdapter(List<Hike> hikes, OnItemClickListener listener) {
        this.hikes = hikes;
        this.listener = listener;
    }

    public void setData(List<Hike> newList) {
        this.hikes = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hike, parent, false);
        return new HikeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike hike = hikes.get(position);
        holder.txtName.setText(hike.getName());
        holder.txtLocation.setText(hike.getLocation());
        String dateLength = hike.getDate() + " - " + hike.getLengthKm() + " km";
        holder.txtDateLength.setText(dateLength);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(hike);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onItemLongClick(hike);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return (hikes == null) ? 0 : hikes.size();
    }

    static class HikeViewHolder extends RecyclerView.ViewHolder {

        TextView txtName, txtLocation, txtDateLength;

        public HikeViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtLocation = itemView.findViewById(R.id.txtLocation);
            txtDateLength = itemView.findViewById(R.id.txtDateLength);
        }
    }
}
