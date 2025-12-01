package com.example.chappelle_project3.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;

@Entity(
        tableName = "items",
        foreignKeys = @ForeignKey(
                entity = Category.class,
                parentColumns = "id",
                childColumns = "categoryId",
                onDelete = ForeignKey.CASCADE
        )
)
public class Item
{

    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public double rating;
    public int categoryId;

    public Item(String title, double rating, int categoryId)
    {
        this.title = title;
        this.rating = rating;
        this.categoryId = categoryId;
    }
}