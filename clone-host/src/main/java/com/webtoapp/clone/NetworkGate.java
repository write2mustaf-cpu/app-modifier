package com.webtoapp.clone;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;

public class NetworkGate {

    public interface Listener {
        void onOffline();

        void onRestored();
    }

    private final Context context;
    private final Handler handler;
    private final Listener listener;
    private final int offlineDelaySeconds;

    private ConnectivityManager manager;
    private ConnectivityManager.NetworkCallback callback;
    private boolean registered;
    private boolean offline;
    private Runnable pendingOffline;

    public NetworkGate(Context context, Handler handler, int offlineDelaySeconds, Listener listener) {
        this.context = context.getApplicationContext();
        this.handler = handler;
        this.offlineDelaySeconds = Math.max(0, offlineDelaySeconds);
        this.listener = listener;
    }

    public boolean isOffline() {
        return offline;
    }

    public void start() {
        if (registered) return;
        manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) return;
        offline = !hasInternet();
        if (offline) notifyOffline();
        callback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                if (hasInternet()) notifyRestored();
            }

            @Override
            public void onLost(Network network) {
                if (!hasInternet()) notifyOffline();
            }

            @Override
            public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
                boolean online = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                if (online) notifyRestored();
                else if (!hasInternet()) notifyOffline();
            }
        };
        try {
            NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();
            manager.registerNetworkCallback(request, callback);
            registered = true;
        } catch (Exception ignored) {
        }
    }

    public void stop() {
        if (!registered || manager == null || callback == null) return;
        try {
            manager.unregisterNetworkCallback(callback);
        } catch (Exception ignored) {
        }
        registered = false;
        cancelPending();
    }

    public boolean hasInternet() {
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
            return capabilities != null
                    && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Exception e) {
            return true;
        }
    }

    private void notifyOffline() {
        if (offline) return;
        offline = true;
        cancelPending();
        if (offlineDelaySeconds <= 0) {
            if (listener != null) listener.onOffline();
            return;
        }
        pendingOffline = () -> {
            if (offline && listener != null) listener.onOffline();
        };
        handler.postDelayed(pendingOffline, offlineDelaySeconds * 1000L);
    }

    private void notifyRestored() {
        cancelPending();
        if (!offline) return;
        offline = false;
        if (listener != null) listener.onRestored();
    }

    private void cancelPending() {
        if (pendingOffline != null) {
            handler.removeCallbacks(pendingOffline);
            pendingOffline = null;
        }
    }
}
