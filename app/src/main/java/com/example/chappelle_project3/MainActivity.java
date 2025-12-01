package com.example.chappelle_project3;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.example.chappelle_project3.models.Category;
import java.util.List;
import android.widget.GridLayout;
import android.widget.ImageView;
import androidx.appcompat.app.AlertDialog;
import android.view.ContextThemeWrapper;



public class MainActivity extends AppCompatActivity
{
    private RecyclerView categoryRecyclerView;
    private CategoryAdapter categoryAdapter;
    private LinearLayout addCategoryButton;
    private AppDatabase db;
    private AppDao appDao;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        db = androidx.room.Room.databaseBuilder(
                        getApplicationContext(),
                        AppDatabase.class,
                        "rankit_db"
                ).fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build();

        appDao = db.appDao();

        initializeDefaultCategories();

        // Setup RecyclerView
        categoryRecyclerView = findViewById(R.id.categoryRecyclerView);
        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        categoryAdapter = new CategoryAdapter(new CategoryAdapter.OnCategoryClickListener()
        {
            @Override
            public void onCategoryClick(Category category)
            {
                Intent intent = new Intent(MainActivity.this, ItemsActivity.class);
                intent.putExtra("CATEGORY_ID", category.id);
                intent.putExtra("CATEGORY_NAME", category.name);
                startActivity(intent);
            }

            @Override
            public void onCategoryLongClick(Category category)
            {
                showCategoryOptionsDialog(category);
            }
        }, appDao);

        categoryRecyclerView.setAdapter(categoryAdapter);

        // Setup add category button
        addCategoryButton = findViewById(R.id.addCategoryButton);
        addCategoryButton.setOnClickListener(view -> openAddCategoryDialog());

        // Load categories from database
        loadCategories();

        ImageView infoButton = findViewById(R.id.infoButton);

        infoButton.setOnClickListener(v ->
        {
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);

            builder.setTitle("How to Use")
                    .setMessage("• Tap a category to open it\n• Long-press a category to edit or delete")
                    .setPositiveButton("Got it", null)
                    .show();
        });


    }

    @Override
    protected void onResume()
    {
        super.onResume();
        loadCategories();
    }

    private void loadCategories()
    {
        List<Category> categories = appDao.getAllCategories();

        // Attach item counts to each category
        for (Category c : categories)
        {
            int count = appDao.getItemCountForCategory(c.id);
            c.itemCount = count;
        }

        // Sort by itemCount
        categories.sort((a, b) -> Integer.compare(b.itemCount, a.itemCount));

        categoryAdapter.setCategories(categories);
    }


    private void initializeDefaultCategories()
    {
        List<Category> existing = appDao.getAllCategories();

        boolean hasMovies = false;
        boolean hasGames = false;
        boolean hasShows = false;

        for (Category cat : existing)
        {
            if (cat.name.equals("Movies")) hasMovies = true;
            if (cat.name.equals("Games")) hasGames = true;
            if (cat.name.equals("Shows")) hasShows = true;
        }

        if (!hasMovies)
        {
            Category c = new Category("Movies", "#00FF00", true);
            c.emoji = "🎬";
            appDao.insertCategory(c);
        }
        if (!hasGames)
        {
            Category c = new Category("Games", "#FF0000", true);
            c.emoji = "🎮";
            appDao.insertCategory(c);
        }
        if (!hasShows)
        {
            Category c = new Category("Shows", "#0000FF", true);
            c.emoji = "📺";
            appDao.insertCategory(c);
        }

    }

    private void showCategoryOptionsDialog(Category category)
    {

        String[] options = category.isDefault
                ? new String[]{"Edit"}
                : new String[]{"Edit", "Delete"};

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(category.name)
                .setItems(options, (dialog, which) ->
                {

                    if (which == 0)
                    {
                        // Edit
                        openEditCategoryDialog(category);
                    }
                    else if (which == 1 && !category.isDefault)
                    {
                        // Delete only for non-default
                        deleteCategoryWithConfirmation(category);
                    }

                })
                .show();
    }


    private void openAddCategoryDialog()
    {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        EditText nameInput = dialogView.findViewById(R.id.categoryNameInput);
        EditText emojiInput = dialogView.findViewById(R.id.emojiInput);


        GridLayout colorGrid = dialogView.findViewById(R.id.colorGrid);
        final String[] selectedColor = {null};


        for (int i = 0; i < colorGrid.getChildCount(); i++)
        {
            View colorView = colorGrid.getChildAt(i);

            colorView.setOnClickListener(v ->
            {

                String colorName = v.getTag().toString();

                int colorInt = ((android.graphics.drawable.ColorDrawable) v.getBackground()).getColor();

                String colorHex = String.format("#%06X", (0xFFFFFF & colorInt));

                selectedColor[0] = colorHex;

                showCustomToast("Selected: " + colorName);
            });
        }


        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());

        dialogView.findViewById(R.id.saveButton).setOnClickListener(v ->
        {
            String name = nameInput.getText().toString().trim();

            if (name.isEmpty() || selectedColor[0] == null)
            {
                showCustomToast("Enter name & color");
                return;
            }

            String emoji = emojiInput.getText().toString().trim();
            if (emoji.isEmpty()) emoji = "🔖"; // fallback icon

            Category category = new Category(name, selectedColor[0]);
            category.emoji = emoji;

            appDao.insertCategory(category);


            showCustomToast("Category added!");
            loadCategories();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void openEditCategoryDialog(Category category)
    {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);

        TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
        dialogTitle.setText("Edit Category");

        EditText nameInput = dialogView.findViewById(R.id.categoryNameInput);
        nameInput.setText(category.name);

        EditText emojiInput = dialogView.findViewById(R.id.emojiInput);
        emojiInput.setText(category.emoji);


        GridLayout colorGrid = dialogView.findViewById(R.id.colorGrid);
        final String[] selectedColor = {category.color};

        for (int i = 0; i < colorGrid.getChildCount(); i++)
        {
            View colorView = colorGrid.getChildAt(i);

            colorView.setOnClickListener(v ->
            {
                String colorName = v.getTag().toString();

                int colorInt = ((android.graphics.drawable.ColorDrawable) v.getBackground()).getColor();
                String colorHex = String.format("#%06X", (0xFFFFFF & colorInt));

                selectedColor[0] = colorHex;

                showCustomToast("Selected: " + colorName);
            });
        }

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());

        dialogView.findViewById(R.id.saveButton).setOnClickListener(v ->
        {
            String name = nameInput.getText().toString().trim();

            if (name.isEmpty() || selectedColor[0] == null)
            {
                showCustomToast("Enter name & color");
                return;
            }
            String emoji = emojiInput.getText().toString().trim();
            category.name = name;
            category.emoji = emoji.isEmpty() ? category.emoji : emoji;
            category.color = selectedColor[0];
            appDao.updateCategory(category);

            showCustomToast("Category updated!");

            loadCategories();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void deleteCategoryWithConfirmation(Category category)
    {

        if (category.isDefault)
        {
            showCustomToast("Default categories cannot be deleted.");
            return;
        }

        int itemCount = appDao.getItemCountForCategory(category.id);

        String message = itemCount > 0
                ? "This category has " + itemCount + " items. Delete anyway?"
                : "Are you sure you want to delete '" + category.name + "'?";

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Category")
                .setMessage(message)
                .setPositiveButton("Delete", (dialog, which) ->
                {
                    appDao.deleteCategory(category);
                    showCustomToast("Category deleted.");
                    loadCategories();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCustomToast(String message)
    {
        View layout = getLayoutInflater().inflate(R.layout.custom_toast, null);
        TextView text = layout.findViewById(R.id.toastText);
        text.setText(message);
        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.show();
    }

}