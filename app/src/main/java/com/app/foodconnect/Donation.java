package com.app.foodconnect;

import androidx.annotation.NonNull;
import androidx.room.Ignore;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

// Define the table name
@Entity(tableName = "donations",
        // This sets up the Foreign Key. It links `donor_id` in this table
        // to the `id` in the `users` table.
        foreignKeys = @ForeignKey(entity = User.class,
                parentColumns = "id",
                childColumns = "donor_id",
                onDelete = ForeignKey.CASCADE))
public class Donation {

    @PrimaryKey(autoGenerate = true)
    public int id;

    // This is the Foreign Key linking to the User
    @ColumnInfo(name = "donor_id", index = true)
    public int donorId;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "quantity")
    public String quantity;

    @ColumnInfo(name = "pickup_location")
    public String pickupLocation;

    // This will just store the file path to an image (CO: 4-2)
    @ColumnInfo(name = "image_path")
    public String imagePath;

    // "Available", "Pending", or "Claimed"
    // --- 2. MAKE THESE TWO CHANGES ---
    @NonNull
    @ColumnInfo(name = "status")
    public String status = "Available"; // Give it a default value

    @ColumnInfo(name = "timestamp")
    public long timestamp;

    // Empty constructor for Room
    public Donation() {}

    @ColumnInfo(name = "expires_at")
    public String expiresAt;

    // --- NEW: Add Latitude and Longitude ---
    @ColumnInfo(name = "latitude")
    public double latitude;

    @ColumnInfo(name = "longitude")
    public double longitude;
    // --- END: NEW ---


    @Ignore
    public Donation(int donorId, String title, String description, String quantity,
                    String pickupLocation, String imagePath, @NonNull String status, long timestamp) {
        this.donorId = donorId;
        this.title = title;
        this.description = description;
        this.quantity = quantity;
        this.pickupLocation = pickupLocation;
        this.imagePath = imagePath;
        this.status = status;
        this.timestamp = timestamp;
    }
}
//package com.app.foodconnect;
//
//import androidx.annotation.NonNull;
//import androidx.room.Ignore;
//import androidx.room.ColumnInfo;
//import androidx.room.Entity;
//import androidx.room.ForeignKey;
//import androidx.room.PrimaryKey;
//
//// Define the table name
//@Entity(tableName = "donations",
//        // This sets up the Foreign Key. It links `donor_id` in this table
//        // to the `id` in the `users` table.
//        foreignKeys = @ForeignKey(entity = User.class,
//                parentColumns = "id",
//                childColumns = "donor_id",
//                onDelete = ForeignKey.CASCADE))
//public class Donation {
//
//    @PrimaryKey(autoGenerate = true)
//    public int id;
//
//    // This is the Foreign Key linking to the User
//    @ColumnInfo(name = "donor_id", index = true)
//    public int donorId;
//
//    @ColumnInfo(name = "title")
//    public String title;
//
//    @ColumnInfo(name = "description")
//    public String description;
//
//    @ColumnInfo(name = "quantity")
//    public String quantity;
//
//    @ColumnInfo(name = "pickup_location")
//    public String pickupLocation;
//
//    // This will just store the file path to an image (CO: 4-2)
//    @ColumnInfo(name = "image_path")
//    public String imagePath;
//
//    // "Available", "Pending", or "Claimed"
//    // --- 2. MAKE THESE TWO CHANGES ---
//    @NonNull
//    @ColumnInfo(name = "status")
//    public String status = "Available"; // Give it a default value
//
//    @ColumnInfo(name = "timestamp")
//    public long timestamp;
//
//    // Empty constructor for Room
//    public Donation() {}
//
//    @ColumnInfo(name = "expires_at")
//    public String expiresAt;
//
//    @Ignore
//    public Donation(int donorId, String title, String description, String quantity,
//                    String pickupLocation, String imagePath, @NonNull String status, long timestamp) {
//        this.donorId = donorId;
//        this.title = title;
//        this.description = description;
//        this.quantity = quantity;
//        this.pickupLocation = pickupLocation;
//        this.imagePath = imagePath;
//        this.status = status;
//        this.timestamp = timestamp;
//    }
//}
