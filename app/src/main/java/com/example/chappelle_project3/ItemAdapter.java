package com.example.chappelle_project3;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.chappelle_project3.models.Item;
import java.util.ArrayList;
import java.util.List;
import com.bumptech.glide.Glide;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder>
{
    private List<Item> items = new ArrayList<>();
    private OnItemActionListener listener;

    public interface OnItemActionListener
    {
        void onDelete(Item item, int position);
        void onItemClick(Item item);
    }

    public ItemAdapter(OnItemActionListener listener)
    {
        this.listener = listener;
    }

    public void setItems(List<Item> items)
    {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position)
    {
        Item item = items.get(position);
        holder.bind(item, position, listener);
    }

    @Override
    public int getItemCount()
    {
        return items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder
    {
        private TextView rankNumber;
        private ImageView rankMedal;
        private TextView itemName;
        private TextView itemRating;
        private ImageView deleteButton;

        public ItemViewHolder(@NonNull View itemView)
        {
            super(itemView);
            rankNumber = itemView.findViewById(R.id.rankNumber);
            rankMedal = itemView.findViewById(R.id.rankMedal);
            itemName = itemView.findViewById(R.id.itemName);
            itemRating = itemView.findViewById(R.id.itemRating);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        public void bind(Item item, int position, OnItemActionListener listener)
        {
            int rank = position + 1;

            // Show medal for top 3, number for others
            if (rank == 1)
            {
                rankNumber.setVisibility(View.GONE);
                rankMedal.setVisibility(View.VISIBLE);
                Glide.with(itemView.getContext())
                        .load(R.drawable.firstplace)
                        .into(rankMedal);
            }
            else if (rank == 2)
            {
                rankNumber.setVisibility(View.GONE);
                rankMedal.setVisibility(View.VISIBLE);
                Glide.with(itemView.getContext())
                        .load(R.drawable.secondplace)
                        .into(rankMedal);
            }
            else if (rank == 3)
            {
                rankNumber.setVisibility(View.GONE);
                rankMedal.setVisibility(View.VISIBLE);
                Glide.with(itemView.getContext())
                        .load(R.drawable.thirdplace)
                        .into(rankMedal);
            }
            else
            {
                rankNumber.setVisibility(View.VISIBLE);
                rankMedal.setVisibility(View.GONE);
                rankNumber.setText(String.valueOf(rank));
            }

            itemName.setText(item.title);
            itemRating.setText(String.format("%.1f", item.rating));

            deleteButton.setOnClickListener(v ->
            {
                if (listener != null)
                {
                    listener.onDelete(item, position);
                }
            });

            itemView.setOnClickListener(v ->
            {
                if (listener != null)
                {
                    listener.onItemClick(item);
                }
            });
        }
    }
}