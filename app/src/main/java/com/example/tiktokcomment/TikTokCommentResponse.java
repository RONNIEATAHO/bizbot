package com.example.tiktokcomment;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TikTokCommentResponse {
    @SerializedName("data")
    private Data data;

    public Data getData() { return data; }

    public static class Data {
        @SerializedName("comments")
        private List<TikTokComment> comments;

        public List<TikTokComment> getComments() { return comments; }
    }

    public static class TikTokComment {
        @SerializedName("text")
        private String text;

        public String getText() { return text; }
    }
}
