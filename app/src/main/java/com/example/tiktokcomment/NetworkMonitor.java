package com.example.tiktokcomment;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

public class NetworkMonitor {

    public interface NetworkStatusListener {
        void onStatusChanged(boolean isConnected);
    }

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;
    private Context context;
    private boolean currentlyConnected = false;
    private NetworkStatusListener listener;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    public NetworkMonitor(Context context, NetworkStatusListener listener) {
        this.context = context;
        this.listener = listener;
        this.connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    private boolean checkCurrentConnection() {
        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) return false;
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        return capabilities != null && 
               capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    public void startMonitoring() {
        currentlyConnected = checkCurrentConnection();
        notifyListener(currentlyConnected);

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities capabilities) {
                boolean hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                                     capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                
                if (hasInternet && !currentlyConnected) {
                    currentlyConnected = true;
                    NotificationHelper.showNotification(context, 
                        NotificationHelper.NETWORK_NOTIF_ID, 
                        "Back Online", 
                        "Internet connection restored.", 
                        android.R.drawable.stat_sys_upload_done);
                    notifyListener(true);
                }
            }

            @Override
            public void onLost(@NonNull Network network) {
                // Check if there's any other network still connected
                if (!checkCurrentConnection()) {
                    if (currentlyConnected) {
                        currentlyConnected = false;
                        NotificationHelper.showNotification(context, 
                            NotificationHelper.NETWORK_NOTIF_ID, 
                            "You are now Offline", 
                            "Please check your internet connection.", 
                            android.R.drawable.stat_notify_error);
                        notifyListener(false);
                    }
                }
            }
        };

        NetworkRequest networkRequest = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
    }

    private void notifyListener(boolean isConnected) {
        if (listener != null) {
            mainHandler.post(() -> listener.onStatusChanged(isConnected));
        }
    }

    public void stopMonitoring() {
        if (connectivityManager != null && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
    }
}
