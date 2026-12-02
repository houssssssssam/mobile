package com.hybridfit.app.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "profile")
public class UserProfile {

    public static final String LEVEL_BEGINNER = "BEGINNER";
    public static final String LEVEL_INTERMEDIATE = "INTERMEDIATE";
    public static final String LEVEL_ADVANCED = "ADVANCED";

    public static final String GOAL_STRENGTH = "STRENGTH";
    public static final String GOAL_ENDURANCE = "ENDURANCE";
    public static final String GOAL_HYBRID = "HYBRID";

    @PrimaryKey
    public int id = 1;

    public String name;
    public int age;
    public String level = LEVEL_INTERMEDIATE;
    public String goal = GOAL_HYBRID;
    public String weightUnit = "kg";
    public String distanceUnit = "km";
    public boolean remindersEnabled = true;
    public int reminderHour = 18;
    public int reminderMinute = 0;
}
