package com.github.pinont.pyrodactylPower;

import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Configuration manager for PyrodactylPower plugin
 * Uses YAML format for configuration
 */
public class ConfigManager {

    private static final String CONFIG_FILE_NAME = "config.yml";
    private final File configFile;
    private final Yaml yaml;

    private String apiUrl;
    private String apiKey;
    private boolean limboEnabled;
    private long serverCheckIntervalMs;
    private long maxWaitTimeMs;
    private long autoStopDelayDefaultMs;
    private boolean autoStopEnabled;
    private final Map<String, ServerConfig> servers = new HashMap<>();

    public ConfigManager(File dataFolder) {
        this.configFile = new File(dataFolder, CONFIG_FILE_NAME);
        this.yaml = new Yaml();
        loadConfig();
    }

    /**
     * Load configuration from YAML file
     */
    private void loadConfig() {
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                Map<String, Object> data = yaml.load(fis);
                
                if (data != null) {
                    this.apiUrl = getString(data, "api_url", "");
                    this.apiKey = getString(data, "api_key", "");
                    this.limboEnabled = getBoolean(data, "limbo_enabled", true);
                    this.serverCheckIntervalMs = getLong(data, "server_check_interval_ms", 5000);
                    this.maxWaitTimeMs = getLong(data, "max_wait_time_ms", 300000);
                    this.autoStopDelayDefaultMs = convertSecondsToMs(getLong(data, "auto_stop_delay_default", 300));
                    this.autoStopEnabled = getBoolean(data, "auto_stop_enabled", true);
                    
                    // Load server configurations
                    loadServers(data);
                }
            } catch (IOException e) {
                System.err.println("Error reading configuration file: " + e.getMessage());
                createDefaultConfig();
            }
        } else {
            createDefaultConfig();
        }
    }
            } catch (IOException e) {
                System.err.println("Error reading configuration file: " + e.getMessage());
                createDefaultConfig();
            }
        } else {
            createDefaultConfig();
        }
    }

    /**
     * Load server configurations from YAML
     */
    @SuppressWarnings("unchecked")
    private void loadServers(Map<String, Object> data) {
        Object serversObj = data.get("servers");
        
        if (serversObj instanceof Map) {
            Map<String, Object> serversMap = (Map<String, Object>) serversObj;
            
            for (Map.Entry<String, Object> entry : serversMap.entrySet()) {
                String serverName = entry.getKey();
                Object serverData = entry.getValue();
                
                if (serverData instanceof Map) {
                    Map<String, Object> serverConfig = (Map<String, Object>) serverData;
                    String serverId = getString(serverConfig, "id", "");
                    
                    if (!serverId.isEmpty()) {
                        long autoStopDelay = getLong(serverConfig, "auto_stop_delay", -1);
                        
                        // Convert seconds to milliseconds, unless it's -1 (disabled)
                        if (autoStopDelay != -1) {
                            autoStopDelay = convertSecondsToMs(autoStopDelay);
                        }
                        
                        boolean whitelist = getBoolean(serverConfig, "whitelist_enabled", false);
                        
                        ServerConfig config = new ServerConfig(serverName, serverId, autoStopDelay, whitelist);
                        servers.put(serverName, config);
                    }
                }
            }
        }
    }
    private void createDefaultConfig() {
        configFile.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(configFile)) {
            // Write YAML header with comments
            writer.write("# PyrodactylPower Configuration File\n");
            writer.write("# Documentation: https://github.com/pinont/pyrodactyl-power\n\n");
            
            writer.write("# Pyrodactyl API Configuration\n");
            writer.write("api_url: https://your-pyrodactyl-instance.com\n");
            writer.write("api_key: your-api-key-here\n\n");
            
            writer.write("# LimboAPI Features\n");
            writer.write("limbo_enabled: true\n");
            writer.write("server_check_interval_ms: 5000\n");
            writer.write("max_wait_time_ms: 300000\n\n");
            
            writer.write("# Auto-Stop Configuration\n");
            writer.write("auto_stop_delay_default: 300\n");
            writer.write("auto_stop_enabled: true\n\n");
            
            writer.write("# Server Configuration\n");
            writer.write("servers:\n");
            writer.write("  survival:\n");
            writer.write("    id: \"12345678\"\n");
            writer.write("    auto_stop_delay: 300\n");
            writer.write("    whitelist_enabled: false\n");
            writer.write("  creative:\n");
            writer.write("    id: \"87654321\"\n");
            writer.write("    auto_stop_delay: 600\n");
            writer.write("    whitelist_enabled: false\n");
            
            // Set loaded values
            this.apiUrl = "https://your-pyrodactyl-instance.com";
            this.apiKey = "your-api-key-here";
            this.limboEnabled = true;
            this.serverCheckIntervalMs = 5000;
            this.maxWaitTimeMs = 300000;
            this.autoStopDelayDefaultMs = 300000;
            this.autoStopEnabled = true;
            
            System.out.println("[PyrodactylPower] Created default configuration at: " + configFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error creating default configuration file: " + e.getMessage());
        }
    }

    /**
     * Helper methods for type conversion
     */
    private String getString(Map<String, Object> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : defaultValue;
    }

    private boolean getBoolean(Map<String, Object> map, String key, boolean defaultValue) {
        Object value = map.get(key);
        return value instanceof Boolean ? (Boolean) value : defaultValue;
    }

    private long getLong(Map<String, Object> map, String key, long defaultValue) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return defaultValue;
    }

    /**
     * Convert seconds to milliseconds
     */
    private long convertSecondsToMs(long seconds) {
        return seconds * 1000;
    }

    // ========== Getters ==========
    
    public String getApiUrl() {
        return apiUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public boolean isLimboEnabled() {
        return limboEnabled;
    }

    public long getServerCheckIntervalMs() {
        return serverCheckIntervalMs;
    }

    public long getMaxWaitTimeMs() {
        return maxWaitTimeMs;
    }

    public long getAutoStopDelayDefaultMs() {
        return autoStopDelayDefaultMs;
    }

    public boolean isAutoStopEnabled() {
        return autoStopEnabled;
    }

    /**
     * Get a server configuration by name
     */
    public ServerConfig getServer(String serverName) {
        return servers.get(serverName);
    }

    /**
     * Get all configured servers
     */
    public Map<String, ServerConfig> getServers() {
        return new HashMap<>(servers);
    }

    /**
     * Get a server configuration by Pyrodactyl server ID
     */
    public ServerConfig getServerById(String pyrodactylId) {
        return servers.values().stream()
                .filter(config -> config.getServerId().equals(pyrodactylId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Get auto-stop delay for a specific server
     * Returns server-specific delay or global default
     */
    public long getAutoStopDelayMs(String serverName) {
        ServerConfig config = getServer(serverName);
        if (config != null && !config.isAutoStopDisabled()) {
            return config.getAutoStopDelayMs();
        }
        return autoStopDelayDefaultMs;
    }

    public boolean isValid() {
        return apiUrl != null && !apiUrl.isEmpty() && !apiUrl.equals("https://your-pyrodactyl-instance.com") &&
                apiKey != null && !apiKey.isEmpty() && !apiKey.equals("your-api-key-here");
    }

    /**
     * Print configuration summary to console
     */
    public void printSummary() {
        System.out.println("[PyrodactylPower] Configuration loaded:");
        System.out.println("[PyrodactylPower]   API URL: " + apiUrl);
        System.out.println("[PyrodactylPower]   Limbo Enabled: " + limboEnabled);
        System.out.println("[PyrodactylPower]   Auto-Stop Enabled: " + autoStopEnabled);
        System.out.println("[PyrodactylPower]   Servers Configured: " + servers.size());
        for (ServerConfig server : servers.values()) {
            System.out.println("[PyrodactylPower]     - " + server.getName() + " (ID: " + server.getServerId() + ")");
        }
    }
}










