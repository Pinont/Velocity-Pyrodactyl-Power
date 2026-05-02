package com.github.pinont.pyrodactylPower;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.slf4j.Logger;

/**
 * Service for interacting with Pyrodactyl API to control server power states
 */
public class PyrodactylAPI {

    private final Logger logger;
    private final String apiUrl;
    private final String apiKey;

    public PyrodactylAPI(String apiUrl, String apiKey, Logger logger) {
        this.apiUrl = apiUrl.endsWith("/") ? apiUrl : apiUrl + "/";
        this.apiKey = apiKey;
        this.logger = logger;
    }

    /**
     * Send a power command to a Pyrodactyl server
     *
     * @param serverId The Pyrodactyl server ID
     * @param signal   The power signal (start, stop, restart, kill)
     * @return true if the request was successful, false otherwise
     */
    public boolean sendPowerCommand(String serverId, String signal) {
        if (!isValidSignal(signal)) {
            logger.warn("Invalid power signal: {}", signal);
            return false;
        }

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            String endpoint = String.format("api/client/servers/%s/power", serverId);
            String url = apiUrl + endpoint;

            HttpPost request = new HttpPost(url);
            request.setHeader("Accept", "application/json");
            request.setHeader("Content-Type", "application/json");
            request.setHeader("Authorization", "Bearer " + apiKey);

            JsonObject body = new JsonObject();
            body.addProperty("signal", signal);

            request.setEntity(new StringEntity(body.toString(), ContentType.APPLICATION_JSON));

            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();

                if (statusCode >= 200 && statusCode < 300) {
                    logger.info("Successfully sent {} command to server {}", signal, serverId);
                    return true;
                } else {
                    logger.warn("Failed to send power command to server {}. Status code: {}",
                            serverId, statusCode);
                    return false;
                }
            }
        } catch (Exception e) {
            logger.error("Error sending power command to server {}: {}", serverId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Start a server
     *
     * @param serverId The Pyrodactyl server ID
     * @return true if the request was successful, false otherwise
     */
    public boolean startServer(String serverId) {
        return sendPowerCommand(serverId, "start");
    }

    /**
     * Stop a server
     *
     * @param serverId The Pyrodactyl server ID
     * @return true if the request was successful, false otherwise
     */
    public boolean stopServer(String serverId) {
        return sendPowerCommand(serverId, "stop");
    }

    /**
     * Restart a server
     *
     * @param serverId The Pyrodactyl server ID
     * @return true if the request was successful, false otherwise
     */
    public boolean restartServer(String serverId) {
        return sendPowerCommand(serverId, "restart");
    }

    /**
     * Kill a server (force stop)
     *
     * @param serverId The Pyrodactyl server ID
     * @return true if the request was successful, false otherwise
     */
    public boolean killServer(String serverId) {
        return sendPowerCommand(serverId, "kill");
    }

    /**
     * Check if the provided signal is valid
     *
     * @param signal The power signal to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidSignal(String signal) {
        return signal.equals("start") || signal.equals("stop") ||
                signal.equals("restart") || signal.equals("kill");
    }
}
