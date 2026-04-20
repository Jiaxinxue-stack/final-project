package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MissionSelectAdapter extends RecyclerView.Adapter<MissionSelectAdapter.MissionViewHolder> {

    public interface OnSelectionChangedListener {
        void onSelectionChanged();
    }

    private ArrayList<CrewMember> crewList;
    private ArrayList<CrewMember> selectedList;
    private OnSelectionChangedListener listener;

    public MissionSelectAdapter(ArrayList<CrewMember> crewList,
                                ArrayList<CrewMember> selectedList,
                                OnSelectionChangedListener listener) {
        this.crewList = crewList;
        this.selectedList = selectedList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MissionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_crew, parent, false);
        return new MissionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MissionViewHolder holder, int position) {
        CrewMember member = crewList.get(position);

        holder.textCrewInfo.setText(member.getInfo());
        holder.imageCrew.setImageResource(getCrewImage(member));

        if (selectedList.contains(member)) {
            holder.itemView.setBackgroundColor(0xFFCCE5FF);
        } else {
            holder.itemView.setBackgroundColor(0x00000000);
        }

        holder.itemView.setOnClickListener(v -> {
            if (selectedList.contains(member)) {
                selectedList.remove(member);
            } else {
                if (selectedList.size() < 2) {
                    selectedList.add(member);
                }
            }

            notifyDataSetChanged();

            if (listener != null) {
                listener.onSelectionChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return crewList == null ? 0 : crewList.size();
    }

    private int getCrewImage(CrewMember member) {
        String type = member.getSpecialization();

        if ("Pilot".equals(type)) return R.drawable.pilot;
        if ("Engineer".equals(type)) return R.drawable.engineer;
        if ("Medic".equals(type)) return R.drawable.medic;
        if ("Scientist".equals(type)) return R.drawable.scientist;
        if ("Soldier".equals(type)) return R.drawable.soldier;

        return R.drawable.pilot;
    }

    static class MissionViewHolder extends RecyclerView.ViewHolder {
        ImageView imageCrew;
        TextView textCrewInfo;

        public MissionViewHolder(@NonNull View itemView) {
            super(itemView);
            imageCrew = itemView.findViewById(R.id.imageCrew);
            textCrewInfo = itemView.findViewById(R.id.textCrewInfo);
        }
    }
}