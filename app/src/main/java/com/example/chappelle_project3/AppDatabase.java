package com.example.chappelle_project3;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.chappelle_project3.models.Category;
import com.example.chappelle_project3.models.Item;

@Database(entities = {Category.class, Item.class}, version = 3)
public abstract class AppDatabase extends RoomDatabase
{
    public abstract AppDao appDao();
}
