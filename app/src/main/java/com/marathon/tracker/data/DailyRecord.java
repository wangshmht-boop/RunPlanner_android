package com.marathon.tracker.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "daily_records")
public class DailyRecord {
    @PrimaryKey
    @NonNull
    public String date; // Format: yyyy-MM-dd

    // --- Plan Data ---
    public String planType; // Jogging, Tempo, Interval, Rest
    public double planDistance;
    public String planPace;
    // For Interval
    public int intervalSets;
    public double intervalDistance;
    public String intervalPace;
    public int intervalRestSeconds;

    // --- Log Data ---
    public boolean hasLog;
    public String logType;
    public double logDistance;
    public String logPace;
    public int logHeartRate;
    public int logFatigue; // 0-10
    public String logNotes;
    public String logImageUri;

    // --- Race Data ---
    public boolean isRaceDay;
    public String raceName;
    public double raceDistance;
    public String raceGoalTime;

    public DailyRecord(@NonNull String date) {
        this.date = date;
    }
}