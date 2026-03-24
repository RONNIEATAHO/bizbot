package com.example.tiktokcomment;

import com.google.gson.annotations.SerializedName;

public class TikTokRequests {
    
    public static class VideoListRequest {
        @SerializedName("cursor")
        private Long cursor;
        @SerializedName("max_count")
        private Integer maxCount;

        public VideoListRequest(Long cursor, Integer maxCount) {
            this.cursor = cursor;
            this.maxCount = maxCount;
        }
    }

    public static class CommentListRequest {
        @SerializedName("video_id")
        private String videoId;
        @SerializedName("cursor")
        private Long cursor;
        @SerializedName("max_count")
        private Integer maxCount;

        public CommentListRequest(String videoId, Long cursor, Integer maxCount) {
            this.videoId = videoId;
            this.cursor = cursor;
            this.maxCount = maxCount;
        }
    }
}
