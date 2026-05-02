package com.github.pinont.pyrodactylPower;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.*;

/**
 * Automatically stops idle servers after a configurable delay
 */
public class ServerAutoStopManager {

    private final Logger logger;
    private final PyrodactylAPI api;
    private final ProxyServer proxyServer;
    private final long autoStopDelayMs;
    private final ScheduledExecutorService executorService;
    
    private final Map<String, ServerIdleData> idleServers = new ConcurrentHashMap<>();
    private final Map<String, Integer> serverPlayerCounts = new ConcurrentHashMap<>();

    private static class ServerIdleData {
        final String serverId;
        final long idleStartTime;
        ScheduledFuture<?> stopTask;

        ServerIdleData(String serverId) {
            this.serverId = serverId;
            this.idleStartTime = System.currentTimeMillis();
        }
    }

    public ServerAutoStopManager(PyrodactylAPI api, ProxyServer proxyServer, 
                               long autoStopDelayMs, Logger logger) {
        this.api = api;
        this.proxyServer = proxyServer;
        this.autoStopDelayMs = autoStopDelayMs;
        this.logger = logger;
        this.executorService = Executors.newScheduledThreadPool(1, r -> {
            Thread t = new Thread(r, "PyrodactylPower-AutoStop");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Called when a player connects to a server
     *
     * @param event The server connected event
     */
    @Subscribe
    public void onPlayerConnected(ServerConnectedEvent event) {
        String serverId = event.getServer().getServerInfo().getName();
        updatePlayerCount(serverId);
        
        // Cancel any scheduled stop for this server
        ServerIdleData data = idleServers.get(serverId);
        if (data != null && data.stopTask != null) {
            data.stopTask.cancel(false);
            idleServers.remove(serverId);
            logger.debug("Cancelled auto-stop for server {} due to player connection", serverId);
        }
    }

    /**
     * Update the player count for a server
     *
     * @param serverId The server ID
     */
    private void updatePlayerCount(String serverId) {
        Optional<RegisteredServer> server = proxyServer.getServer(serverId);
        if (server.isPresent()) {
            int playerCount = server.get().getPlayersConnected().size();
            serverPlayerCounts.put(serverId, playerCount);
            logger.debug("Server {} has {} players", serverId, playerCount);
        }
    }

    /**
     * Schedule a server to stop after the configured delay
     *
     * @param serverId The server ID
     */
    private void scheduleServerStop(String serverId) {
        // Don't schedule if already scheduled
        if (idleServers.containsKey(serverId)) {
            return;
        }

        ServerIdleData idleData = new ServerIdleData(serverId);
        
        ScheduledFuture<?> task = executorService.schedule(() -> {
            // Double check that server is still empty
            if (getServerPlayerCount(serverId) == 0) {
                logger.info("Auto-stopping idle server: {}", serverId);
                if (api.stopServer(serverId)) {
                    logger.info("Successfully auto-stopped server: {}", serverId);
                } else {
                    logger.warn("Failed to auto-stop server: {}", serverId);
                }
            } else {
                logger.debug("Server {} is no longer idle, cancelling stop", serverId);
            }
            idleServers.remove(serverId);
        }, autoStopDelayMs, TimeUnit.MILLISECONDS);
        
        idleData.stopTask = task;
        idleServers.put(serverId, idleData);
        
        logger.info("Scheduled auto-stop for idle server {} in {} seconds", 
                serverId, autoStopDelayMs / 1000);
    }

    /**
     * Get the current player count for a server
     *
     * @param serverId The server ID
     * @return number of players on that server
     */
    public int getServerPlayerCount(String serverId) {
        return serverPlayerCounts.getOrDefault(serverId, 0);
    }

    /**
     * Check if a server is scheduled for auto-stop
     *
     * @param serverId The server ID
     * @return true if scheduled for stop
     */
    public boolean isScheduledForStop(String serverId) {
        return idleServers.containsKey(serverId);
    }

    /**
     * Cancel auto-stop for a server
     *
     * @param serverId The server ID
     */
    public void cancelAutoStop(String serverId) {
        ServerIdleData data = idleServers.remove(serverId);
        if (data != null && data.stopTask != null) {
            data.stopTask.cancel(false);
            logger.debug("Cancelled auto-stop for server {}", serverId);
        }
    }

    /**
     * Get idle servers scheduled for stop
     *
     * @return collection of idle server IDs
     */
    public Collection<String> getIdleServers() {
        return new ArrayList<>(idleServers.keySet());
    }

    /**
     * Refresh all server player counts
     */
    public void refreshAllServerCounts() {
        proxyServer.getAllServers().forEach(server -> {
            String serverId = server.getServerInfo().getName();
            int playerCount = server.getPlayersConnected().size();
            serverPlayerCounts.put(serverId, playerCount);
        });
    }

    /**
     * Shutdown the auto-stop manager
     */
    public void shutdown() {
        idleServers.values().forEach(data -> {
            if (data.stopTask != null) {
                data.stopTask.cancel(false);
            }
        });
        executorService.shutdownNow();
    }
}




