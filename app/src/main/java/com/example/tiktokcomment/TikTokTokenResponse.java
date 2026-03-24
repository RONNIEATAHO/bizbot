package com.example.tiktokcomment;

import com.google.gson.annotations.SerializedName;

public class TikTokTokenResponse {
    @SerializedName("access_token")
    private String accessToken;
    
    @SerializedName("expires_in")
    private int expiresIn;
    
    @SerializedName("refresh_token")
    private String refreshToken;

    @SerializedName("error")
    private String error;

    @SerializedName("error_description")
    private String errorDescription;

    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public String getError() { return error; }
}
