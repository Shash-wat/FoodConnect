package com.app.foodconnect;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface DonationDao {

    @Insert
    void insert(Donation donation);

    // Gets all donations for a specific donor, newest first
    @Query("SELECT * FROM donations WHERE donor_id = :donorId ORDER BY timestamp DESC")
    LiveData<List<Donation>> getDonationsByDonor(int donorId);

    // Gets all donations that are "Available", newest first (for Recipients)
    @Query("SELECT * FROM donations WHERE status = 'Available' ORDER BY timestamp DESC")
    LiveData<List<Donation>> getAllAvailableDonations();

    // Gets a single donation by its ID (for the detail screen)
    @Query("SELECT * FROM donations WHERE id = :donationId LIMIT 1")
    Donation getDonationById(int donationId);

    // To claim food
    @Query("UPDATE donations SET status = :newStatus WHERE id = :donationId")
    void updateDonationStatus(int donationId, String newStatus);
}