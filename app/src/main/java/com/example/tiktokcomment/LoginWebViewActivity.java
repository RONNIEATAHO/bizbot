package com.example.tiktokcomment;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginWebViewActivity extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_webview);

        webView = findViewById(R.id.loginWebView);
        progressBar = findViewById(R.id.webViewProgressBar);

        String clientKey = getIntent().getStringExtra("client_key");
        String redirectUri = getIntent().getStringExtra("redirect_uri");
        String scope = getIntent().getStringExtra("scope");

        Uri authUri = new Uri.Builder()
                .scheme("https")
                .authority("www.tiktok.com")
                .path("/v2/auth/authorize/")
                .appendQueryParameter("client_key", clientKey)
                .appendQueryParameter("scope", scope)
                .appendQueryParameter("response_type", "code")
                .appendQueryParameter("redirect_uri", redirectUri)
                .build();

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                
                // Handle TikTok OAuth redirect
                if (url.startsWith(redirectUri)) {
                    Uri uri = Uri.parse(url);
                    String code = uri.getQueryParameter("code");
                    if (code != null) {
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("code", code);
                        setResult(RESULT_OK, resultIntent);
                        finish();
                        return true;
                    }
                }

                // Handle custom URL schemes (e.g., snssdk1233://) for TikTok app login
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(intent);
                        return true;
                    } catch (ActivityNotFoundException e) {
                        // TikTok app not installed or can't handle the URL
                        Toast.makeText(LoginWebViewActivity.this, "TikTok app not found. Please login via web.", Toast.LENGTH_SHORT).show();
                        return true;
                    } catch (Exception e) {
                        return false;
                    }
                }

                return false;
            }
        });

        webView.loadUrl(authUri.toString());
    }
}
