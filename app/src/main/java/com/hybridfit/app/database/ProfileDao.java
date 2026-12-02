package com.hybridfit.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.hybridfit.app.models.UserProfile;

@Dao
public interface ProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void save(UserProfile profile);

    @Query("SELECT * FROM profile WHERE id = 1")
    UserProfile get();

    @Query("SELECT * FROM profile WHERE id = 1")
    LiveData<UserProfile> observe();
}
