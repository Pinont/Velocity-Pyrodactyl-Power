package com.github.pinont.pyrodactylPower;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Checks the status of Pyrodactyl servers
 */
public class ServerStatusChecker {

    private final Logger logger;
    private final String apiUrl;
    private final String apiKey;
    private final Map<String, Boolean> statusCache = new HashMap<>();

    public ServerStatusChecker(String apiUrl, String apiKey, Logger logger) {
        this.apiUrl = apiUrl.endsWith("/") ? apiUrl : apiUrl + "/";
        this.apiKey = apiKey;
        this.logger = logger;
    }

    /**
     * Check if a server is online
     *
     * @param serverId The server ID
     * @return true if server is online, false otherwise
     */
    public boolean isServerOnline(String serverId) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            String endpoint = String.format("api/client/servers/%s", serverId);
            String url = apiUrl + endpoint;

            HttpGet request = new HttpGet(url);
            request.setHeader("Accept", "application/json");
            request.setHeader("Authorization", "Bearer " + apiKey);

            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();

                if (statusCode >= 200 && statusCode < 300) {
                    String responseBody = EntityUtils.toString(response.getEntity());
                    JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
                    
                    if (json.has("attributes")) {
                        JsonObject attributes = json.getAsJsonObject("attributes");
                        boolean isRunning = attributes.has("is_suspended") && 
                                          !attributes.get("is_suspended").getAsBoolean();
                        
                        // Check if the server state is running
                        if (attributes.has("current_state")) {
                            String state = attributes.get("current_state").getAsString();
                            isRunning = "running".equalsIgnoreCase(state);
                        }
                        
                        statusCache.put(serverId, isRunning);
                        return isRunning;
                    }
                } else if (statusCode == 404) {
                    logger.warn("Server {} not found", serverId);
                    statusCache.put(serverId, false);
                    return false;
                }
            }
        } catch (Exception e) {
            logger.error("Error checking server {} status: {}", serverId, e.getMessage());
        }
        
        return statusCache.getOrDefault(serverId, false);
    }

    /**
     * Check server status asynchronously
     *
     * @param serverId The server ID
     * @return CompletableFuture with the status
     */
    public CompletableFuture<Boolean> isServerOnlineAsync(String serverId) {
        return CompletableFuture.supplyAsync(() -> isServerOnline(serverId));
    }

    /**
     * Get cached server status
     *
     * @param serverId The server ID
     * @return cached status or false if not cached
     */
    public boolean getCachedStatus(String serverId) {
        return statusCache.getOrDefault(serverId, false);
    }

    /**
     * Clear status cache for a server
     *
     * @param serverId The server ID
     */
    public void clearCache(String serverId) {
        statusCache.remove(serverId);
    }
}
