package com.app.foodconnect; // Your package name

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "requests",
        // This ensures one recipient can't request the same donation multiple times
        indices = {@Index(value = {"donation_id", "recipient_id"}, unique = true)},
        foreignKeys = {
                @ForeignKey(entity = Donation.class,
                        parentColumns = "id",
                        childColumns = "donation_id",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = User.class,
                        parentColumns = "id",
                        childColumns = "donor_id",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = User.class,
                        parentColumns = "id",
                        childColumns = "recipient_id",
                        onDelete = ForeignKey.CASCADE)
        })
public class Request {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "donation_id", index = true)
    public int donationId;

    @ColumnInfo(name = "donor_id", index = true)
    public int donorId;

    @ColumnInfo(name = "recipient_id", index = true)
    public int recipientId;

    // Status can be: "Pending", "Approved", "Rejected"
    @ColumnInfo(name = "status")
    public String status;

    @ColumnInfo(name = "timestamp")
    public long timestamp;

    // We add these two fields to store the names,
    // so we don't have to do complex database queries later.
    // This is called "denormalization" and is good for performance.
    @ColumnInfo(name = "donation_title")
    public String donationTitle;

    @ColumnInfo(name = "recipient_name")
    public String recipientName;

    public Request() {}
}