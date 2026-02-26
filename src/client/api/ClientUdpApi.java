package client.api;

import client.ClientApi;

/**
 * UDP API wrapper: request/response, can hook ResponseListener.
 */
public class ClientUdpApi {
    private final ClientApi api;
    private ResponseListener listener;

    public ClientUdpApi(String host, int port) {
        this.api = new ClientApi(host, port);
    }

    public void setResponseListener(ResponseListener listener) {
        this.listener = listener;
    }

    public String call(String request) throws Exception {
        String response = api.call(request);
        if (listener != null) {
            listener.onResponse(request, response);
        }
        return response;
    }
}
