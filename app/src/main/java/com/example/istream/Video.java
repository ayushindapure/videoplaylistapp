package com.example.istream;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "playlist")
public class Video {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "user_id")
    public int userId;

    @ColumnInfo(name = "url")
    public String url;

    public Video(int userId, String url) {
        this.userId = userId;
        this.url = url;
    }
}