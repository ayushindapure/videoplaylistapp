package com.example.istream;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlaylistActivity extends AppCompatActivity implements PlaylistAdapter.OnVideoClickListener {

    private RecyclerView recyclerView;
    private PlaylistAdapter adapter;
    private List<Video> videoList = new ArrayList<>();
    private AppDatabase db;
    private SessionManager sessionManager;
    private TextView tvEmpty;
    private Button btnLogout;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist);

        sessionManager = new SessionManager(this);
        db = AppDatabase.getInstance(this);

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty      = findViewById(R.id.tvEmpty);
        btnLogout    = findViewById(R.id.btnLogout);

        adapter = new PlaylistAdapter(videoList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (dialog, which) -> {
                        sessionManager.clearSession();
                        Intent intent = new Intent(PlaylistActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        loadPlaylist();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPlaylist();
    }

    private void loadPlaylist() {
        int userId = sessionManager.getUserId();
        executor.execute(() -> {
            List<Video> videos = db.videoDao().getPlaylistForUser(userId);
            runOnUiThread(() -> {
                videoList.clear();
                videoList.addAll(videos);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(videoList.isEmpty()
                        ? android.view.View.VISIBLE
                        : android.view.View.GONE);
            });
        });
    }

    @Override
    public void onVideoClick(Video video) {
        // Navigate back to HomeActivity and play video
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("url", video.url);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public void onVideoDelete(Video video) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Video")
                .setMessage("Remove this video from your playlist?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    executor.execute(() -> {
                        db.videoDao().delete(video.id);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Removed from playlist", Toast.LENGTH_SHORT).show();
                            loadPlaylist();
                        });
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}