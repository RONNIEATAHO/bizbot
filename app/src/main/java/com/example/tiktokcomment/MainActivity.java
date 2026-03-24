package com.example.tiktokcomment;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String BASE_URL = "https://open.api.tiktok.com/";
    
    // Configured with your provided keys
    private String clientKey = "sbaw8322z5fkg3q5te";
    private String clientSecret = "2tRlkO9mj6ZcdIrFWWio9MMeDNiJPZlw";
    // TikTok V2 requires space-separated scopes. 
    // user.info.basic might be deprecated in some regions, user.info.profile is the newer standard.
    private String scope = "user.info.profile video.list comment.list";
    private String redirectUri = "https://sbaw8322z5fkg3q5te.com/tiktok";

    private Button btnLinkAccount;
    private ProgressBar progressBar;
    private TextView tvNetworkStatus;
    
    private AccountManager accountManager;
    private TikTokApiService apiService;
    private BatteryReceiver batteryReceiver;
    private NetworkMonitor networkMonitor;

    private final ActivityResultLauncher<Intent> loginWebViewLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String code = result.getData().getStringExtra("code");
                    if (code != null) exchangeToken(code);
                } else {
                    progressBar.setVisibility(View.GONE);
                    btnLinkAccount.setEnabled(true);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        accountManager = new AccountManager(this);
        
        // Skip registration if accounts already exist
        boolean forceLogin = getIntent().getBooleanExtra("force_login", false);
        if (!forceLogin && !accountManager.getAccounts().isEmpty()) {
            startActivity(new Intent(this, AccountActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        btnLinkAccount = findViewById(R.id.btnLinkAccount);
        progressBar = findViewById(R.id.progressBar);
        tvNetworkStatus = findViewById(R.id.tvNetworkStatus);

        btnLinkAccount.setOnClickListener(v -> launchInAppLogin());

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(TikTokApiService.class);

        // Register Receivers and Monitors
        batteryReceiver = new BatteryReceiver();
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

        networkMonitor = new NetworkMonitor(this, isConnected -> {
            if (tvNetworkStatus != null) {
                tvNetworkStatus.setVisibility(isConnected ? View.GONE : View.VISIBLE);
            }
        });
        networkMonitor.startMonitoring();
    }

    private void launchInAppLogin() {
        progressBar.setVisibility(View.VISIBLE);
        btnLinkAccount.setEnabled(false);

        Intent loginIntent = new Intent(this, LoginWebViewActivity.class);
        loginIntent.putExtra("client_key", clientKey);
        loginIntent.putExtra("redirect_uri", redirectUri);
        loginIntent.putExtra("scope", scope);
        loginWebViewLauncher.launch(loginIntent);
    }

    private void exchangeToken(String code) {
        apiService.getAccessToken(
            clientKey,
            clientSecret,
            code,
            "authorization_code",
            redirectUri
        ).enqueue(new Callback<TikTokTokenResponse>() {
            @Override
            public void onResponse(@NonNull Call<TikTokTokenResponse> call, @NonNull Response<TikTokTokenResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    fetchUserInfo(response.body().getAccessToken());
                } else {
                    showError("Auth Failed: TikTok API rejected the request. Check your Client Secret.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<TikTokTokenResponse> call, @NonNull Throwable t) {
                showError("Network Error: " + t.getMessage());
            }
        });
    }

    private void fetchUserInfo(String accessToken) {
        apiService.getUserInfo("Bearer " + accessToken, "display_name").enqueue(new Callback<TikTokUserResponse>() {
            @Override
            public void onResponse(@NonNull Call<TikTokUserResponse> call, @NonNull Response<TikTokUserResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnLinkAccount.setEnabled(true);
                
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    String username = response.body().getData().getUser().getDisplayName();
                    accountManager.addAccount(new Account(username, accessToken));
                    startActivity(new Intent(MainActivity.this, AccountActivity.class));
                    finish();
                } else {
                    showError("TikTok API error: Profile info not found.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<TikTokUserResponse> call, @NonNull Throwable t) {
                showError("Verification Failed: " + t.getMessage());
            }
        });
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        btnLinkAccount.setEnabled(true);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (batteryReceiver != null) unregisterReceiver(batteryReceiver);
        if (networkMonitor != null) networkMonitor.stopMonitoring();
    }
}
