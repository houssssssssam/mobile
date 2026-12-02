package com.hybridfit.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.hybridfit.app.models.Workout;

import java.util.List;

@Dao
public interface WorkoutDao {

    @Insert
    long insert(Workout workout);

    @Update
    void update(Workout workout);

    @Delete
    void delete(Workout workout);

    @Query("SELECT * FROM workouts ORDER BY date DESC")
    LiveData<List<Workout>> observeAll();

    @Query("SELECT * FROM workouts WHERE id = :id")
    LiveData<Workout> observeById(long id);

    @Query("SELECT * FROM workouts WHERE id = :id")
    Workout getById(long id);

    @Query("SELECT * FROM workouts ORDER BY date ASC")
    List<Workout> getAll();

    @Query("SELECT COUNT(*) FROM workouts")
    int count();

    @Query("DELETE FROM workouts")
    void deleteAll();
}
