package com.github.pinont.pyrodactylPower;

/**
 * Configuration for a single server
 */
public class ServerConfig {
    
    private final String name;
    private final String serverId;
    private final long autoStopDelayMs;
    private final boolean whitelistEnabled;

    public ServerConfig(String name, String serverId, long autoStopDelayMs, boolean whitelistEnabled) {
        this.name = name;
        this.serverId = serverId;
        this.autoStopDelayMs = autoStopDelayMs;
        this.whitelistEnabled = whitelistEnabled;
    }

    public String getName() {
        return name;
    }

    public String getServerId() {
        return serverId;
    }

    public long getAutoStopDelayMs() {
        return autoStopDelayMs;
    }

    public boolean isWhitelistEnabled() {
        return whitelistEnabled;
    }

    /**
     * Check if auto-stop is disabled for this server (-1 means disabled)
     */
    public boolean isAutoStopDisabled() {
        return autoStopDelayMs == -1;
    }

    @Override
    public String toString() {
        return "ServerConfig{" +
                "name='" + name + '\'' +
                ", serverId='" + serverId + '\'' +
                ", autoStopDelayMs=" + autoStopDelayMs +
                ", whitelistEnabled=" + whitelistEnabled +
                '}';
    }
}
