package com.example.chappelle_project3;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import com.example.chappelle_project3.models.Category;
import com.example.chappelle_project3.models.Item;

import java.util.List;

@Dao
public interface AppDao
{

    // --- CATEGORY QUERIES ---
    @Insert
    long insertCategory(Category category);

    @Query("SELECT * FROM categories ORDER BY isDefault DESC, id ASC")
    List<Category> getAllCategories();

    @Delete
    void deleteCategory(Category category);

    @Update
    void updateCategory(Category category);


    // --- ITEM QUERIES ---
    @Insert
    long insertItem(Item item);

    @Query("SELECT * FROM items WHERE categoryId = :catId ORDER BY rating DESC")
    List<Item> getItemsForCategory(int catId);

    @Query("SELECT COUNT(*) FROM items WHERE categoryId = :catId")
    int getItemCountForCategory(int catId);

    @Delete
    void deleteItem(Item item);

    @Update
    void updateItem(Item item);
}