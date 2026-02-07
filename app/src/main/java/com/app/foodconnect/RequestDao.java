package com.app.foodconnect; // Your package name

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RequestDao {

    @Insert
    void insert(Request request);

    // Get all requests made BY a specific recipient (for "My Requests" screen)
    @Query("SELECT * FROM requests WHERE recipient_id = :recipientId ORDER BY timestamp DESC")
    LiveData<List<Request>> getRequestsByRecipient(int recipientId);

    // Get all pending requests FOR a specific donation (for "Manage Requests" screen)
    @Query("SELECT * FROM requests WHERE donation_id = :donationId AND status = 'Pending' ORDER BY timestamp ASC")
    LiveData<List<Request>> getPendingRequestsForDonation(int donationId);

    // Get a specific request
    @Query("SELECT * FROM requests WHERE id = :requestId LIMIT 1")
    Request getRequestById(int requestId);

    // Check if a user has already requested an item
    @Query("SELECT * FROM requests WHERE donation_id = :donationId AND recipient_id = :recipientId LIMIT 1")
    Request getRequestByDonationAndRecipient(int donationId, int recipientId);

    // Update the status of a request (e.g., "Approved", "Rejected")
    @Query("UPDATE requests SET status = :newStatus WHERE id = :requestId")
    void updateRequestStatus(int requestId, String newStatus);

    // When a request is approved, reject all *other* pending requests for that donation
    @Query("UPDATE requests SET status = 'Rejected' WHERE donation_id = :donationId AND id != :approvedRequestId AND status = 'Pending'")
    void rejectOtherPendingRequests(int donationId, int approvedRequestId);
}