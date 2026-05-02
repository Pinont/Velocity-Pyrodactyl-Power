package com.github.pinont.pyrodactylPower;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.*;

/**
 * Manages players in limbo while servers are starting
 */
public class PlayerLimboManager {

    private final Logger logger;
    private final ProxyServer proxyServer;
    private final ServerStatusChecker statusChecker;
    private final Object limboFactory;
    private final long maxWaitTimeMs;
    private final long serverCheckIntervalMs;
    
    private final Map<UUID, PlayerWaitingData> waitingPlayers = new ConcurrentHashMap<>();
    private final ScheduledExecutorService executorService;

    private static class PlayerWaitingData {
        final Player player;
        final String targetServerId;
        final long startTime;
        
        PlayerWaitingData(Player player, String targetServerId) {
            this.player = player;
            this.targetServerId = targetServerId;
            this.startTime = System.currentTimeMillis();
        }
    }

    public PlayerLimboManager(ProxyServer proxyServer, ServerStatusChecker statusChecker,
                            Object limboFactory, long maxWaitTimeMs, 
                            long serverCheckIntervalMs, Logger logger) {
        this.proxyServer = proxyServer;
        this.statusChecker = statusChecker;
        this.limboFactory = limboFactory;
        this.maxWaitTimeMs = maxWaitTimeMs;
        this.serverCheckIntervalMs = serverCheckIntervalMs;
        this.logger = logger;
        this.executorService = Executors.newScheduledThreadPool(1, r -> {
            Thread t = new Thread(r, "PyrodactylPower-LimboChecker");
            t.setDaemon(true);
            return t;
        });
        
        startStatusCheckingTask();
    }

    /**
     * Send a player to limbo while waiting for server to start
     *
     * @param player The player to send to limbo
     * @param targetServerId The server ID to wait for
     */
    public void sendPlayerToLimbo(Player player, String targetServerId) {
        if (limboFactory == null) {
            logger.warn("LimboAPI is not available, cannot send player {} to limbo", player.getUsername());
            player.disconnect(Component.text("LimboAPI is not configured properly!")
                    .color(NamedTextColor.RED));
            return;
        }

        try {
            // Use reflection to create limbo world (avoiding direct dependency on LimboAPI)
            createAndSendToLimbo(player, targetServerId);
        } catch (Exception e) {
            logger.error("Error sending player to limbo: {}", e.getMessage());
            player.disconnect(Component.text("Error: Could not create limbo server!")
                    .color(NamedTextColor.RED));
        }
    }

    /**
     * Create limbo world and send player using reflection
     */
    private void createAndSendToLimbo(Player player, String targetServerId) throws Exception {
        try {
            // Try to get the Dimension class
            Class<?> dimensionClass = Class.forName("net.elytrium.limboapi.api.chunk.Dimension");
            Object theVoid = dimensionClass.getField("THE_VOID").get(null);
            
            // Create limbo world
            var createLimbo = limboFactory.getClass()
                    .getMethod("createLimbo", dimensionClass);
            Object limboBuilder = createLimbo.invoke(limboFactory, theVoid);
            
            var setShouldReceiveDamage = limboBuilder.getClass()
                    .getMethod("setShouldReceiveDamage", boolean.class);
            setShouldReceiveDamage.invoke(limboBuilder, false);
            
            Class<?> gameModeClass = Class.forName("net.elytrium.limboapi.api.GameMode");
            Object adventure = gameModeClass.getField("ADVENTURE").get(null);
            var setGameMode = limboBuilder.getClass()
                    .getMethod("setGameMode", gameModeClass);
            setGameMode.invoke(limboBuilder, adventure);
            
            var build = limboBuilder.getClass().getMethod("build");
            Object limboWorld = build.invoke(limboBuilder);
            
            // Connect player to limbo (cast Object safely at runtime)
            var connectionRequest = player.createConnectionRequest((com.velocitypowered.api.proxy.server.RegisteredServer) limboWorld);
            connectionRequest.connect().thenRun(() -> {
                waitingPlayers.put(player.getUniqueId(), 
                        new PlayerWaitingData(player, targetServerId));
                
                player.sendMessage(Component.text()
                        .append(Component.text("Server is starting... ", NamedTextColor.YELLOW))
                        .append(Component.text(targetServerId, NamedTextColor.GREEN))
                        .build());
                
                logger.info("Player {} sent to limbo, waiting for server {}", 
                        player.getUsername(), targetServerId);
            });
        } catch (ClassNotFoundException e) {
            logger.error("LimboAPI classes not found, ensure LimboAPI plugin is installed");
            throw e;
        }
    }

    /**
     * Start the background task to check server status and transfer players
     */
    private void startStatusCheckingTask() {
        executorService.scheduleAtFixedRate(this::checkAndTransferPlayers, 
                1000, serverCheckIntervalMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Check if servers are online and transfer waiting players
     */
    private void checkAndTransferPlayers() {
        List<UUID> toRemove = new ArrayList<>();
        
        waitingPlayers.forEach((uuid, waitingData) -> {
            Player player = waitingData.player;
            String targetServerId = waitingData.targetServerId;
            long elapsedTime = System.currentTimeMillis() - waitingData.startTime;

            // Check if player is still online
            if (!player.isActive()) {
                toRemove.add(uuid);
                logger.debug("Removing disconnected player {} from waitlist", player.getUsername());
                return;
            }

            // Check if max wait time exceeded
            if (elapsedTime > maxWaitTimeMs) {
                toRemove.add(uuid);
                player.disconnect(Component.text()
                        .append(Component.text("Server startup timeout (", NamedTextColor.RED))
                        .append(Component.text(maxWaitTimeMs / 1000 + "s", NamedTextColor.YELLOW))
                        .append(Component.text(")", NamedTextColor.RED))
                        .build());
                logger.warn("Player {} timeout waiting for server {}", player.getUsername(), targetServerId);
                return;
            }

            // Check if server is now online
            if (statusChecker.isServerOnline(targetServerId)) {
                toRemove.add(uuid);
                transferPlayerToServer(player, targetServerId);
                logger.info("Server {} is online, transferring player {}", 
                        targetServerId, player.getUsername());
            }
        });

        toRemove.forEach(waitingPlayers::remove);
    }

    /**
     * Transfer a player from limbo to the target server
     *
     * @param player The player to transfer
     * @param targetServerId The target server ID
     */
    private void transferPlayerToServer(Player player, String targetServerId) {
        Optional<RegisteredServer> targetServer = proxyServer.getServer(targetServerId);
        
        if (targetServer.isEmpty()) {
            logger.warn("Target server {} is not registered", targetServerId);
            player.disconnect(Component.text("Server is not registered on proxy!")
                    .color(NamedTextColor.RED));
            return;
        }

        player.createConnectionRequest(targetServer.get())
                .connect()
                .thenAccept(result -> {
                    if (result.isSuccessful()) {
                        player.sendMessage(Component.text()
                                .append(Component.text("✓ ", NamedTextColor.GREEN))
                                .append(Component.text("Connected to ", NamedTextColor.GRAY))
                                .append(Component.text(targetServerId, NamedTextColor.GREEN))
                                .build());
                        logger.info("Player {} transferred to server {}", 
                                player.getUsername(), targetServerId);
                    } else {
                        player.disconnect(Component.text("Could not connect to server!")
                                .color(NamedTextColor.RED));
                        logger.warn("Failed to transfer player {} to server {}", 
                                player.getUsername(), targetServerId);
                    }
                })
                .exceptionally(e -> {
                    logger.error("Error transferring player {} to server {}: {}", 
                            player.getUsername(), targetServerId, e.getMessage());
                    return null;
                });
    }

    /**
     * Get the number of players waiting in limbo
     *
     * @return number of waiting players
     */
    public int getWaitingPlayersCount() {
        return waitingPlayers.size();
    }

    /**
     * Get players waiting for a specific server
     *
     * @param serverId The server ID
     * @return list of players waiting for that server
     */
    public List<Player> getPlayersWaitingFor(String serverId) {
        List<Player> result = new ArrayList<>();
        waitingPlayers.values().stream()
                .filter(data -> data.targetServerId.equals(serverId))
                .forEach(data -> result.add(data.player));
        return result;
    }

    /**
     * Shutdown the limbo manager
     */
    public void shutdown() {
        executorService.shutdownNow();
    }
}





