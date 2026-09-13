package com.slotsaloon.mobile.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.slotsaloon.mobile.data.local.dao.BookingDao;
import com.slotsaloon.mobile.data.local.dao.TriageDao;
import com.slotsaloon.mobile.data.local.entity.BookingEntity;
import com.slotsaloon.mobile.data.local.entity.ServiceEntity;
import com.slotsaloon.mobile.data.local.entity.StaffEntity;
import com.slotsaloon.mobile.data.local.entity.TriageResponseEntity;

@Database(entities = {
        BookingEntity.class,
        StaffEntity.class,
        ServiceEntity.class,
        TriageResponseEntity.class
}, version = 1, exportSchema = false)
public abstract class SalonDatabase extends RoomDatabase {
    private static final String DB_NAME = "slotsaloon_master.db";
    private static volatile SalonDatabase sInstance;

    public abstract BookingDao bookingDao();
    public abstract TriageDao triageDao();

    public static synchronized SalonDatabase getInstance(Context context) {
        if (sInstance == null) {
            sInstance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    SalonDatabase.class,
                    DB_NAME
            ).fallbackToDestructiveMigration().build();
        }
        return sInstance;
    }
}
