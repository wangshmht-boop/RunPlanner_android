package com.marathon.tracker.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_table")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public int age;
    public float weight;

    public User(String name, int age, float weight) {
        this.name = name;
        this.age = age;
        this.weight = weight;
    }
}