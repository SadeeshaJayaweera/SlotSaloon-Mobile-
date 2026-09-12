package com.slotsaloon.mobile.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.slotsaloon.mobile.data.local.entity.TriageResponseEntity;
import java.util.List;

@Dao
public interface TriageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertResponse(TriageResponseEntity response);

    @Query("SELECT * FROM triage_responses WHERE customerId = :customerId ORDER BY recordedAt DESC LIMIT 1")
    TriageResponseEntity getLatestForCustomer(String customerId);

    @Query("SELECT * FROM triage_responses ORDER BY recordedAt DESC")
    List<TriageResponseEntity> getAllResponses();
}
