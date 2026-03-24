package com.example.tiktokcomment;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface TikTokApiService {

    // Auth: Exchange Code for Access Token
    @FormUrlEncoded
    @POST("v2/oauth/token/")
    Call<TikTokTokenResponse> getAccessToken(
        @Field("client_key") String clientKey,
        @Field("client_secret") String clientSecret,
        @Field("code") String code,
        @Field("grant_type") String grantType,
        @Field("redirect_uri") String redirectUri
    );

    @GET("v2/user/info/")
    Call<TikTokUserResponse> getUserInfo(
        @Header("Authorization") String token,
        @Query("fields") String fields
    );

    @POST("v2/video/list/")
    Call<TikTokVideoResponse> getUserVideos(
        @Header("Authorization") String token,
        @Body TikTokRequests.VideoListRequest request
    );

    @POST("v2/video/comments/list/")
    Call<TikTokCommentResponse> getVideoComments(
        @Header("Authorization") String token,
        @Body TikTokRequests.CommentListRequest request
    );

    // Automation: Post a comment (Requires specific TikTok permissions)
    @FormUrlEncoded
    @POST("v2/video/comment/post/")
    Call<Void> postComment(
        @Header("Authorization") String token,
        @Field("video_id") String videoId,
        @Field("text") String text
    );
}
