package com.example.tiktokcomment;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TikTokVideoResponse {
    @SerializedName("data")
    private Data data;

    public Data getData() { return data; }

    public static class Data {
        @SerializedName("videos")
        private List<TikTokVideo> videos;

        public List<TikTokVideo> getVideos() { return videos; }
    }

    public static class TikTokVideo {
        @SerializedName("id")
        private String id;
        @SerializedName("title")
        private String title;
        @SerializedName("video_description")
        private String description;

        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
    }
}
