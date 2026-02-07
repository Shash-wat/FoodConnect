package com.app.foodconnect; // Your package name

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

// This @Entity annotation tells Room to create an SQLite table for this object.
@Entity(tableName = "users")
public class User {

    // @PrimaryKey defines the unique ID for each row.
    // autoGenerate = true means Room will automatically assign a new ID (1, 2, 3...)
    @PrimaryKey(autoGenerate = true)
    public int id;

    // @ColumnInfo specifies the name of the column in the table.
    @ColumnInfo(name = "full_name")
    public String fullName;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "password")
    public String password;

    // "Donor" or "Recipient"
    @ColumnInfo(name = "user_type")
    public String userType;

    // Note: Room needs a public constructor or getters/setters.
    // For simplicity in a course project, we'll make the fields public.

    // Room also needs an empty constructor
    public User() {}

    @Ignore
    public User(String fullName, String email, String password, String userType) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.userType = userType;
    }
}