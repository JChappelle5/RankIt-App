package com.example.chappelle_project3;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.chappelle_project3.models.Category;
import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>
{

    private List<Category> categories = new ArrayList<>();
    private OnCategoryClickListener listener;
    private AppDao appDao;

    public interface OnCategoryClickListener
    {
        void onCategoryClick(Category category);
        void onCategoryLongClick(Category category);
    }

    public CategoryAdapter(OnCategoryClickListener listener, AppDao appDao)
    {
        this.listener = listener;
        this.appDao = appDao;
    }

    public void setCategories(List<Category> categories)
    {
        this.categories = categories;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.category_item, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position)
    {
        Category category = categories.get(position);
        holder.bind(category, listener, appDao);
    }

    @Override
    public int getItemCount()
    {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder
    {
        private LinearLayout categoryItemLayout;
        private TextView categoryTitle;
        private TextView categoryRankCount;
        private TextView categoryEmoji;

        public CategoryViewHolder(@NonNull View itemView)
        {
            super(itemView);
            categoryItemLayout = itemView.findViewById(R.id.categoryItemLayout);
            categoryTitle = itemView.findViewById(R.id.categoryTitle);
            categoryRankCount = itemView.findViewById(R.id.categoryRankCount);
            categoryEmoji = itemView.findViewById(R.id.categoryEmoji);
        }

        public void bind(Category category, OnCategoryClickListener listener, AppDao appDao)
        {
            categoryTitle.setText(category.name);

            int count = appDao.getItemCountForCategory(category.id);
            categoryRankCount.setText(String.valueOf(count));

            // Show emoji
            if (category.emoji != null && !category.emoji.isEmpty())
            {
                categoryEmoji.setText(category.emoji);
            }
            else
            {
                categoryEmoji.setText("🔖");
            }

            // Background color
            try
            {
                categoryItemLayout.setBackgroundColor(Color.parseColor(category.color));
            }
            catch (Exception e)
            {
                categoryItemLayout.setBackgroundColor(Color.WHITE);
            }

            // Click listeners
            itemView.setOnClickListener(v -> listener.onCategoryClick(category));
            itemView.setOnLongClickListener(v ->
            {
                listener.onCategoryLongClick(category);
                return true;
            });
        }

    }
}