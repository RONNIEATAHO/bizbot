package com.example.tiktokcomment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CommentsActivity extends AppCompatActivity {

    private static final String TAG = "CommentsActivity";
    private static final String BASE_URL = "https://open.api.tiktok.com/";
    private TikTokApiService apiService;
    private CommentAdapter adapter;
    private List<String> commentList = new ArrayList<>();
    private String accessToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comments);

        Video video = (Video) getIntent().getSerializableExtra("video");
        accessToken = getIntent().getStringExtra("access_token");

        if (video == null || accessToken == null) {
            Toast.makeText(this, "Missing video or account data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView titleHeader = findViewById(R.id.videoTitleHeader);
        titleHeader.setText("Comments: " + video.getTitle());

        RecyclerView recyclerView = findViewById(R.id.recyclerViewComments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CommentAdapter(commentList);
        recyclerView.setAdapter(adapter);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(TikTokApiService.class);

        Button btnAnalyze = findViewById(R.id.btnAnalyze);
        TextView sentimentResult = findViewById(R.id.sentimentResult);

        btnAnalyze.setOnClickListener(v -> {
            if (commentList.isEmpty()) {
                Toast.makeText(this, "No comments to analyze", Toast.LENGTH_SHORT).show();
                return;
            }
            // Mock AI Analysis based on comment size or random
            Random random = new Random();
            int positive = random.nextInt(101);
            int negative = 100 - positive;
            
            String result = "Analysis Result:\nPositive: " + positive + "%\nNegative: " + negative + "%";
            sentimentResult.setText(result);
            sentimentResult.setVisibility(View.VISIBLE);
        });

        fetchComments(video.getId());
    }

    private void fetchComments(String videoId) {
        String authHeader = "Bearer " + accessToken;

        apiService.getVideoComments(authHeader, new TikTokRequests.CommentListRequest(videoId, null, 20)).enqueue(new Callback<TikTokCommentResponse>() {
            @Override
            public void onResponse(@NonNull Call<TikTokCommentResponse> call, @NonNull Response<TikTokCommentResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<TikTokCommentResponse.TikTokComment> apiComments = response.body().getData().getComments();
                    commentList.clear();
                    if (apiComments != null) {
                        for (TikTokCommentResponse.TikTokComment c : apiComments) {
                            commentList.add(c.getText());
                        }
                    }
                    adapter.notifyDataSetChanged();
                    if (commentList.isEmpty()) {
                        Toast.makeText(CommentsActivity.this, "No comments found for this video", Toast.LENGTH_LONG).show();
                    }
                } else {
                    String error = "Failed to fetch comments: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            error += " - " + response.errorBody().string();
                        }
                    } catch (Exception ignored) {}
                    Log.e(TAG, error);
                    Toast.makeText(CommentsActivity.this, error, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<TikTokCommentResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Network Error: " + t.getMessage());
                Toast.makeText(CommentsActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
