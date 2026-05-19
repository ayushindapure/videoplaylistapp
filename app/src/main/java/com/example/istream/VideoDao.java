package com.example.istream;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface VideoDao {

    @Insert
    void insert(Video video);

    @Query("SELECT * FROM playlist WHERE user_id = :userId")
    List<Video> getPlaylistForUser(int userId);

    @Query("DELETE FROM playlist WHERE id = :videoId")
    void delete(int videoId);
}