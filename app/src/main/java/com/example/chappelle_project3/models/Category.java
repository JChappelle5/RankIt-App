package com.example.chappelle_project3.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories")
public class Category
{

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String color;
    public String emoji;
    public boolean isDefault;
    @Ignore
    public int itemCount = 0;


    // main constructor for Room
    public Category(String name, String color, boolean isDefault)
    {
        this.name = name;
        this.color = color;
        this.isDefault = isDefault;
        this.emoji= "";
    }

    // convenience constructor for user-created categories
    @Ignore
    public Category(String name, String color)
    {
        this.name = name;
        this.color = color;
        this.isDefault = false;
        this.emoji = "";
    }
}