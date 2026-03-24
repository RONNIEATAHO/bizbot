package com.example.tiktokcomment;

import java.io.Serializable;

public class Account implements Serializable {
    private String username;
    private String accessToken;
    private String profileImageUrl;

    public Account(String username, String accessToken) {
        this.username = username;
        this.accessToken = accessToken;
    }

    public String getUsername() { return username; }
    public String getAccessToken() { return accessToken; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
}
