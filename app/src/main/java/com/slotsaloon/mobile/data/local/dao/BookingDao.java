package com.slotsaloon.mobile.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.slotsaloon.mobile.data.local.entity.BookingEntity;
import java.util.List;

@Dao
public interface BookingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBooking(BookingEntity booking);

    @Update
    void updateBooking(BookingEntity booking);

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    BookingEntity getBookingById(String id);

    @Query("SELECT * FROM bookings WHERE startTimeMillis >= :start AND endTimeMillis <= :end ORDER BY startTimeMillis ASC")
    List<BookingEntity> getBookingsInRange(long start, long end);

    @Query("SELECT * FROM bookings WHERE isSynced = 0")
    List<BookingEntity> getUnsyncedBookings();
}
