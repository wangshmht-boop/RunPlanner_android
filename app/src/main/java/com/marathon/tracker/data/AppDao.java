package com.marathon.tracker.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface AppDao {
    // --- User ---
    @Query("SELECT * FROM user_table LIMIT 1")
    LiveData<User> getUser();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(User user);

    // --- Records ---
    @Query("SELECT * FROM daily_records WHERE date = :date")
    LiveData<DailyRecord> getRecordLive(String date);

    @Query("SELECT * FROM daily_records WHERE date = :date")
    DailyRecord getRecordSync(String date);

    @Query("SELECT * FROM daily_records WHERE date BETWEEN :startDate AND :endDate")
    LiveData<List<DailyRecord>> getRecordsBetween(String startDate, String endDate);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRecord(DailyRecord record);

    @Query("DELETE FROM daily_records WHERE date = :date")
    void deleteRecord(String date);
}