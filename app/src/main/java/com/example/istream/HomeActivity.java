package com.example.istream;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HomeActivity extends AppCompatActivity {

    private EditText etYoutubeUrl;
    private Button btnPlay, btnAddToPlaylist, btnMyPlaylist, btnLogout;
    private WebView webView;
    private AppDatabase db;
    private SessionManager sessionManager;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sessionManager = new SessionManager(this);
        db = AppDatabase.getInstance(this);

        etYoutubeUrl     = findViewById(R.id.etYoutubeUrl);
        btnPlay          = findViewById(R.id.btnPlay);
        btnAddToPlaylist = findViewById(R.id.btnAddToPlaylist);
        btnMyPlaylist    = findViewById(R.id.btnMyPlaylist);
        btnLogout        = findViewById(R.id.btnLogout);
        webView          = findViewById(R.id.webView);

        // Configure WebView for YouTube iFrame
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setDomStorageEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());

        // Handle back press (replaces deprecated onBackPressed)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // Check if launched from playlist with a URL
        String urlFromPlaylist = getIntent().getStringExtra("url");
        if (urlFromPlaylist != null && !urlFromPlaylist.isEmpty()) {
            etYoutubeUrl.setText(urlFromPlaylist);
            playVideo(urlFromPlaylist);
        }

        btnPlay.setOnClickListener(v -> {
            String url = etYoutubeUrl.getText().toString().trim();
            if (url.isEmpty()) {
                Toast.makeText(this, "Please enter a YouTube URL", Toast.LENGTH_SHORT).show();
                return;
            }
            playVideo(url);
        });

        btnAddToPlaylist.setOnClickListener(v -> {
            String url = etYoutubeUrl.getText().toString().trim();
            if (url.isEmpty()) {
                Toast.makeText(this, "Please enter a YouTube URL first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (extractVideoId(url) == null) {
                Toast.makeText(this, "Invalid YouTube URL", Toast.LENGTH_SHORT).show();
                return;
            }
            addToPlaylist(url);
        });

        btnMyPlaylist.setOnClickListener(v ->
                startActivity(new Intent(this, PlaylistActivity.class))
        );

        btnLogout.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Logout", (dialog, which) -> {
                            sessionManager.clearSession();
                            webView.loadUrl("about:blank");
                            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    public void playVideo(String url) {
        String videoId = extractVideoId(url);
        if (videoId == null) {
            Toast.makeText(this, "Invalid YouTube URL. Please check and try again.", Toast.LENGTH_LONG).show();
            return;
        }

        String html = "<!DOCTYPE html><html><body style='margin:0;padding:0;background:#000;'>"
                + "<iframe width='100%' height='100%' "
                + "src='https://www.youtube.com/embed/" + videoId + "?autoplay=1' "
                + "frameborder='0' "
                + "allow='accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture' "
                + "allowfullscreen></iframe>"
                + "</body></html>";

        webView.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null);
    }

    private void addToPlaylist(String url) {
        int userId = sessionManager.getUserId();
        executor.execute(() -> {
            db.videoDao().insert(new Video(userId, url));
            runOnUiThread(() ->
                    Toast.makeText(this, "Added to playlist!", Toast.LENGTH_SHORT).show()
            );
        });
    }

    /**
     * Extracts YouTube video ID from various URL formats:
     * - https://www.youtube.com/watch?v=VIDEO_ID
     * - https://youtu.be/VIDEO_ID
     * - https://www.youtube.com/embed/VIDEO_ID
     * - https://m.youtube.com/watch?v=VIDEO_ID
     * - https://www.youtube.com/shorts/VIDEO_ID
     */
    public static String extractVideoId(String url) {
        if (url == null || url.isEmpty()) return null;

        String[] patterns = {
                "(?:youtube\\.com/watch\\?v=|youtu\\.be/|youtube\\.com/embed/|youtube\\.com/v/)([a-zA-Z0-9_-]{11})",
                "(?:youtube\\.com/shorts/)([a-zA-Z0-9_-]{11})"
        };

        for (String patternStr : patterns) {
            Pattern pattern = Pattern.compile(patternStr);
            Matcher matcher = pattern.matcher(url);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        return null;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String url = intent.getStringExtra("url");
        if (url != null && !url.isEmpty()) {
            etYoutubeUrl.setText(url);
            playVideo(url);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}