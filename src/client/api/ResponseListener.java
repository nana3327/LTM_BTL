package client.api;

/**
 * Listen/trigger when a UDP response is received (for UI refresh, logging, etc.).
 */
@FunctionalInterface
public interface ResponseListener {
    void onResponse(String request, String response);
}
