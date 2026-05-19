package com.example.istream;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.VideoViewHolder> {

    private final List<Video> videos;
    private final OnVideoClickListener listener;

    public interface OnVideoClickListener {
        void onVideoClick(Video video);
        void onVideoDelete(Video video);
    }

    public PlaylistAdapter(List<Video> videos, OnVideoClickListener listener) {
        this.videos = videos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        Video video = videos.get(position);
        holder.tvUrl.setText(video.url);

        holder.itemView.setOnClickListener(v -> listener.onVideoClick(video));
        holder.btnDelete.setOnClickListener(v -> listener.onVideoDelete(video));
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        TextView tvUrl;
        ImageButton btnDelete;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUrl     = itemView.findViewById(R.id.tvUrl);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}