package com.github.pinont.pyrodactylPower;

import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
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
    private long autoStopDelayMs;
    private boolean autoStopEnabled;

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
                    this.autoStopDelayMs = getLong(data, "auto_stop_delay_ms", 300000);
                    this.autoStopEnabled = getBoolean(data, "auto_stop_enabled", true);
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
     * Create a default configuration file in YAML format
     */
    private void createDefaultConfig() {
        configFile.getParentFile().mkdirs();
        
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("# PyrodactylPower Configuration", null);
        config.put("api_url", "https://your-pyrodactyl-instance.com");
        config.put("api_key", "your-api-key-here");
        config.put("", null); // Empty line
        config.put("# LimboAPI Configuration", null);
        config.put("limbo_enabled", true);
        config.put("server_check_interval_ms", 5000);
        config.put("max_wait_time_ms", 300000);
        config.put("", null); // Empty line
        config.put("# Auto-Stop Configuration", null);
        config.put("auto_stop_delay_ms", 300000);
        config.put("auto_stop_enabled", true);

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
            
            writer.write("# Auto-Stop Idle Servers\n");
            writer.write("auto_stop_delay_ms: 300000\n");
            writer.write("auto_stop_enabled: true\n");
            
            // Set loaded values
            this.apiUrl = "https://your-pyrodactyl-instance.com";
            this.apiKey = "your-api-key-here";
            this.limboEnabled = true;
            this.serverCheckIntervalMs = 5000;
            this.maxWaitTimeMs = 300000;
            this.autoStopDelayMs = 300000;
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

    // Getters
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

    public long getAutoStopDelayMs() {
        return autoStopDelayMs;
    }

    public boolean isAutoStopEnabled() {
        return autoStopEnabled;
    }

    public boolean isValid() {
        return apiUrl != null && !apiUrl.isEmpty() && !apiUrl.equals("https://your-pyrodactyl-instance.com") &&
                apiKey != null && !apiKey.isEmpty() && !apiKey.equals("your-api-key-here");
    }
}




