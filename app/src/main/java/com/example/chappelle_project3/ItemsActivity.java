package com.example.chappelle_project3;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.example.chappelle_project3.models.Item;
import java.util.List;


public class ItemsActivity extends AppCompatActivity
{

    private RecyclerView itemsRecyclerView;
    private ItemAdapter itemAdapter;
    private TextView categoryNameText;
    private LinearLayout addItemButton;
    private ImageView backButton;
    private AppDatabase db;
    private AppDao appDao;
    private int categoryId;
    private String categoryName;
    private TextView firstPlaceText;
    private TextView secondPlaceText;
    private TextView thirdPlaceText;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items);

        // Get category info from intent
        categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
        categoryName = getIntent().getStringExtra("CATEGORY_NAME");

        if (categoryId == -1)
        {
            showCustomToast("Error loading category");
            finish();
            return;
        }

        // Initialize database
        db = androidx.room.Room.databaseBuilder(
                        getApplicationContext(),
                        AppDatabase.class,
                        "rankit_db"
                ).fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build();

        appDao = db.appDao();

        // Setup views
        categoryNameText = findViewById(R.id.categoryNameText);
        categoryNameText.setText(categoryName);

        backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        addItemButton = findViewById(R.id.addItemButton);
        addItemButton.setOnClickListener(v -> openAddItemDialog());

        // Setup podium texts
        firstPlaceText = findViewById(R.id.firstPlaceText);
        secondPlaceText = findViewById(R.id.secondPlaceText);
        thirdPlaceText = findViewById(R.id.thirdPlaceText);

        // Setup RecyclerView
        itemsRecyclerView = findViewById(R.id.itemsRecyclerView);
        itemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        itemAdapter = new ItemAdapter(new ItemAdapter.OnItemActionListener()
        {
            @Override
            public void onDelete(Item item, int position) {
                deleteItem(item);
            }

            @Override
            public void onItemClick(Item item) {
                openEditItemDialog(item);
            }
        });

        itemsRecyclerView.setAdapter(itemAdapter);

        loadItems();

        ImageView infoButton = findViewById(R.id.infoButton);

        infoButton.setOnClickListener(v ->
        {
            AlertDialog.Builder builder = new AlertDialog.Builder(ItemsActivity.this);

            builder.setTitle("How to Use")
                    .setMessage("• Long-press an item to edit")
                    .setPositiveButton("Got it", null)
                    .show();
        });
    }

    private void loadItems()
    {
        List<Item> items = appDao.getItemsForCategory(categoryId);
        itemAdapter.setItems(items);
        updatePodium(items);
    }

    private void updatePodium(List<Item> items)
    {
        // Clear podium first
        firstPlaceText.setText("---");
        secondPlaceText.setText("---");
        thirdPlaceText.setText("---");

        // Fill in top 3 if they exist
        if (items.size() >= 1)
        {
            firstPlaceText.setText(items.get(0).title);
        }
        if (items.size() >= 2)
        {
            secondPlaceText.setText(items.get(1).title);
        }
        if (items.size() >= 3)
        {
            thirdPlaceText.setText(items.get(2).title);
        }
    }

    private void openAddItemDialog()
    {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_item, null);
        EditText nameInput = dialogView.findViewById(R.id.itemNameInput);
        EditText ratingInput = dialogView.findViewById(R.id.itemRatingInput);

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());

        dialogView.findViewById(R.id.saveButton).setOnClickListener(v ->
        {
            String name = nameInput.getText().toString().trim();
            String ratingStr = ratingInput.getText().toString().trim();

            if (name.isEmpty() || ratingStr.isEmpty())
            {
                showCustomToast("Enter both name & rating");
                return;
            }

            try
            {
                double rating = Double.parseDouble(ratingStr);

                if (rating < 0 || rating > 10)
                {
                    showCustomToast("Rating must be between 0 & 10");
                    return;
                }

                Item item = new Item(name, rating, categoryId);
                appDao.insertItem(item);

                showCustomToast("Item added!");
                loadItems();
                dialog.dismiss();

            }
            catch (NumberFormatException e)
            {
                showCustomToast("Invalid rating number");
            }
        });

        dialog.show();
    }

    private void openEditItemDialog(Item item)
    {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_item, null);
        EditText nameInput = dialogView.findViewById(R.id.itemNameInput);
        EditText ratingInput = dialogView.findViewById(R.id.itemRatingInput);

        // Prefill with existing values
        nameInput.setText(item.title);
        ratingInput.setText(String.valueOf(item.rating));

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        // Change dialog title
        TextView titleText = dialogView.findViewById(R.id.dialogTitle);
        if (titleText != null)
        {
            titleText.setText("Edit Item");
        }

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());

        dialogView.findViewById(R.id.saveButton).setOnClickListener(v ->
        {
            String name = nameInput.getText().toString().trim();
            String ratingStr = ratingInput.getText().toString().trim();

            if (name.isEmpty() || ratingStr.isEmpty())
            {
                showCustomToast("Enter both name & rating");
                return;
            }

            try
            {
                double rating = Double.parseDouble(ratingStr);

                if (rating < 0 || rating > 10)
                {
                    showCustomToast("Rating must be between 0 & 10");
                    return;
                }

                item.title = name;
                item.rating = rating;
                appDao.updateItem(item);

                showCustomToast("Item updated");
                loadItems();
                dialog.dismiss();

            }
            catch (NumberFormatException e)
            {
                showCustomToast("Invalid rating number");
            }
        });

        dialog.show();
    }

    private void deleteItem(Item item)
    {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete '" + item.title + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    appDao.deleteItem(item);
                    loadItems();
                    showCustomToast("Item deleted");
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