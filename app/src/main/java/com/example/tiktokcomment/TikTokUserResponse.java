package com.example.tiktokcomment;

import com.google.gson.annotations.SerializedName;

public class TikTokUserResponse {
    @SerializedName("data")
    private Data data;

    public Data getData() { return data; }

    public static class Data {
        @SerializedName("user")
        private User user;

        public User getUser() { return user; }
    }

    public static class User {
        @SerializedName("display_name")
        private String displayName;
        @SerializedName("avatar_url")
        private String avatarUrl;

        public String getDisplayName() { return displayName; }
        public String getAvatarUrl() { return avatarUrl; }
    }
}
