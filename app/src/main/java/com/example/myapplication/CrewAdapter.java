package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CrewAdapter extends RecyclerView.Adapter<CrewAdapter.CrewViewHolder> {

    public interface OnCrewClickListener {
        void onCrewClick(CrewMember member);
    }

    private ArrayList<CrewMember> crewList;
    private String currentLocation;
    private OnCrewClickListener listener;

    public CrewAdapter(ArrayList<CrewMember> crewList, String currentLocation, OnCrewClickListener listener) {
        this.crewList = crewList;
        this.currentLocation = currentLocation;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CrewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_crew, parent, false);
        return new CrewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CrewViewHolder holder, int position) {
        CrewMember member = crewList.get(position);

        holder.textCrewInfo.setText(member.getInfo());

        String type = member.getSpecialization();
        if (type.equals("Pilot")) {
            holder.imageCrew.setImageResource(R.drawable.pilot);
        } else if (type.equals("Engineer")) {
            holder.imageCrew.setImageResource(R.drawable.engineer);
        } else if (type.equals("Medic")) {
            holder.imageCrew.setImageResource(R.drawable.medic);
        } else if (type.equals("Scientist")) {
            holder.imageCrew.setImageResource(R.drawable.scientist);
        } else if (type.equals("Soldier")) {
            holder.imageCrew.setImageResource(R.drawable.soldier);
        }

        holder.itemView.setOnClickListener(view -> {
            if (listener != null) {
                listener.onCrewClick(member);
            }
        });

        holder.itemView.setOnLongClickListener(view -> {
            if (currentLocation.equals("Quarters")) {

                int simulatorCount = DataManager.getInstance().getCrewCountByLocation("Simulator");
                if (simulatorCount >= 2) {
                    Toast.makeText(view.getContext(), "Simulator is full (max 2)", Toast.LENGTH_SHORT).show();
                    return true;
                }

                member.setLocation("Simulator");
                Toast.makeText(view.getContext(), member.getName() + " moved to Simulator", Toast.LENGTH_SHORT).show();

                crewList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, crewList.size());
                return true;

            } else if (currentLocation.equals("Simulator")) {

                int missionControlCount = DataManager.getInstance().getCrewCountByLocation("MissionControl");
                if (missionControlCount >= 2) {
                    Toast.makeText(view.getContext(), "Mission Control is full (max 2)", Toast.LENGTH_SHORT).show();
                    return true;
                }

                member.setLocation("MissionControl");
                Toast.makeText(view.getContext(), member.getName() + " moved to Mission Control", Toast.LENGTH_SHORT).show();

                crewList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, crewList.size());
                return true;

            } else if (currentLocation.equals("MissionControl")) {

                member.setLocation("Quarters");
                Toast.makeText(view.getContext(), member.getName() + " returned to Quarters", Toast.LENGTH_SHORT).show();

                crewList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, crewList.size());
                return true;
            }

            return false;
        });
    }

    @Override
    public int getItemCount() {
        return crewList == null ? 0 : crewList.size();
    }

    public static class CrewViewHolder extends RecyclerView.ViewHolder {
        TextView textCrewInfo;
        ImageView imageCrew;

        public CrewViewHolder(@NonNull View itemView) {
            super(itemView);
            textCrewInfo = itemView.findViewById(R.id.textCrewInfo);
            imageCrew = itemView.findViewById(R.id.imageCrew);
        }
    }
}