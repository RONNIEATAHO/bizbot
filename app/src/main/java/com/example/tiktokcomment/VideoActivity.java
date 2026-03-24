package com.example.tiktokcomment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class VideoActivity extends AppCompatActivity implements VideoAdapter.OnVideoClickListener {

    private static final String TAG = "VideoActivity";
    private static final String BASE_URL = "https://open.api.tiktok.com/";
    
    private TikTokApiService apiService;
    private VideoAdapter adapter;
    private List<Video> videoList = new ArrayList<>();
    private ProgressBar progressBar;
    private String accessToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video);

        progressBar = findViewById(R.id.progressBar);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewVideos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new VideoAdapter(videoList, this);
        recyclerView.setAdapter(adapter);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(TikTokApiService.class);

        accessToken = getIntent().getStringExtra("access_token");
        if (accessToken != null) {
            fetchVideos();
        } else {
            Toast.makeText(this, "No access token found", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchVideos() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + accessToken;

        apiService.getUserVideos(authHeader, new TikTokRequests.VideoListRequest(null, 20)).enqueue(new Callback<TikTokVideoResponse>() {
            @Override
            public void onResponse(@NonNull Call<TikTokVideoResponse> call, @NonNull Response<TikTokVideoResponse> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<TikTokVideoResponse.TikTokVideo> apiVideos = response.body().getData().getVideos();
                    videoList.clear();
                    if (apiVideos != null) {
                        for (TikTokVideoResponse.TikTokVideo v : apiVideos) {
                            videoList.add(new Video(v.getId(), v.getTitle(), v.getDescription()));
                        }
                    }
                    adapter.notifyDataSetChanged();
                    if (videoList.isEmpty()) {
                        Toast.makeText(VideoActivity.this, "No videos found in this TikTok account", Toast.LENGTH_LONG).show();
                    }
                } else {
                    String error = "API Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            error += ": " + response.errorBody().string();
                        }
                    } catch (Exception ignored) {}
                    Log.e(TAG, error);
                    Toast.makeText(VideoActivity.this, error, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<TikTokVideoResponse> call, @NonNull Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Network Error: " + t.getMessage());
                Toast.makeText(VideoActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onVideoClick(Video video) {
        Intent intent = new Intent(this, CommentsActivity.class);
        intent.putExtra("video", video);
        intent.putExtra("access_token", accessToken);
        startActivity(intent);
    }
}
