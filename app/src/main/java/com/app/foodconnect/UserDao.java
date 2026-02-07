package com.app.foodconnect; // Your package name

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

// @Dao tells Room this is a Data Access Object
@Dao
public interface UserDao {

    // @Insert tells Room to generate the code to insert a User
    @Insert
    void insert(User user);

    // @Query lets us write our own SQL.
    // This query finds a user by their email and password.
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);

    // This query checks if an email already exists.
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    User getUserById(int userId);

    @Update
    void updateUser(User user);
}