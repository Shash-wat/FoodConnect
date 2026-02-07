package com.app.foodconnect;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {User.class, Donation.class, Request.class}, version = 6)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract DonationDao donationDao();

    // 2. ADD THE NEW DAO
    public abstract RequestDao requestDao();

    private static volatile AppDatabase INSTANCE;

    static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "foodconnect_final_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
//package com.app.foodconnect; // Your package name
//
//import android.content.Context;
//import androidx.room.Database;
//import androidx.room.Room;
//import androidx.room.RoomDatabase;
//
//// 1. ADD 'Request.class' AND BUMP THE VERSION
//@Database(entities = {User.class, Donation.class, Request.class}, version = 5)
//public abstract class AppDatabase extends RoomDatabase {
//
//    public abstract UserDao userDao();
//    public abstract DonationDao donationDao();
//
//    // 2. ADD THE NEW DAO
//    public abstract RequestDao requestDao();
//
//    private static volatile AppDatabase INSTANCE;
//
//    static AppDatabase getDatabase(final Context context) {
//        if (INSTANCE == null) {
//            synchronized (AppDatabase.class) {
//                if (INSTANCE == null) {
//                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
//                                    AppDatabase.class, "foodconnect_final_db")
//                            // This will wipe the database and recreate it.
//                            // You must uninstall your app for this to work.
//                            .fallbackToDestructiveMigration()
//                            .build();
//                }
//            }
//        }
//        return INSTANCE;
//    }
//}