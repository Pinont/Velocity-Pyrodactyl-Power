package com.github.pinont.pyrodactylPower;

import com.google.inject.Inject;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.Optional;

@Plugin(
        id = "pyrodactyl-power",
        name = "pyrodactyl-power",
        version = "1.0-SNAPSHOT",
        authors = {"pinont"}
)
public class PyrodactylPower {

    @Inject
    private Logger logger;

    @Inject
    private ProxyServer proxyServer;

    @Inject
    private Path dataDirectory;

    private PyrodactylAPI api;
    private ConfigManager configManager;
    private ServerStatusChecker statusChecker;
    private PlayerLimboManager limboManager;
    private ServerAutoStopManager autoStopManager;
    private ServerJoinListener joinListener;

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        logger.info("Initializing PyrodactylPower plugin...");

        // Load configuration
        configManager = new ConfigManager(dataDirectory.toFile());

        if (!configManager.isValid()) {
            logger.warn("PyrodactylPower is not configured properly!");
            logger.warn("Please edit the configuration file at: {}/{}",
                    dataDirectory, "pyrodactyl-power.json");
            return;
        }

        // Initialize API
        api = new PyrodactylAPI(configManager.getApiUrl(), configManager.getApiKey(), logger);
        statusChecker = new ServerStatusChecker(configManager.getApiUrl(), configManager.getApiKey(), logger);

        // Initialize LimboAPI integration if enabled
        if (configManager.isLimboEnabled()) {
            initializeLimboIntegration();
        }

        // Register commands
        registerCommands();

        logger.info("PyrodactylPower plugin initialized successfully!");
        logger.info("API URL: {}", configManager.getApiUrl());
        logger.info("Limbo Integration: {}", configManager.isLimboEnabled() ? "ENABLED" : "DISABLED");
        logger.info("Auto-Stop Enabled: {}", configManager.isAutoStopEnabled() ? "YES" : "NO");
    }

    /**
     * Initialize LimboAPI integration components
     */
    private void initializeLimboIntegration() {
        try {
            // Try to get LimboFactory using reflection
            Class<?> limbFactoryClass = Class.forName("net.elytrium.limboapi.api.LimboFactory");
            var getApiMethod = limbFactoryClass.getMethod("getApi");
            var optionalApi = (Optional<?>) getApiMethod.invoke(null);

            if (optionalApi.isEmpty()) {
                logger.warn("LimboAPI is not available! Limbo features will be disabled.");
                return;
            }

            Object limboFactory = optionalApi.get();

            // Initialize player limbo manager
            limboManager = new PlayerLimboManager(
                    proxyServer,
                    statusChecker,
                    limboFactory,
                    configManager.getMaxWaitTimeMs(),
                    configManager.getServerCheckIntervalMs(),
                    logger
            );

            // Initialize auto-stop manager if enabled
            if (configManager.isAutoStopEnabled()) {
                autoStopManager = new ServerAutoStopManager(
                        api,
                        proxyServer,
                        configManager.getAutoStopDelayMs(),
                        logger
                );
                
                // Register auto-stop listener
                EventManager eventManager = proxyServer.getEventManager();
                eventManager.register(this, autoStopManager);
            }

            // Initialize and register join listener only if we can get it working
            // For now, skip the join listener as it requires advanced Velocity event handling
            // joinListener = new ServerJoinListener(...)
            // eventManager.register(this, joinListener);

            logger.info("LimboAPI integration initialized successfully!");
            logger.info("Max wait time: {} seconds", configManager.getMaxWaitTimeMs() / 1000);
            logger.info("Server check interval: {} ms", configManager.getServerCheckIntervalMs());
            if (configManager.isAutoStopEnabled()) {
                logger.info("Auto-stop delay: {} seconds", configManager.getAutoStopDelayMs() / 1000);
            }
        } catch (ClassNotFoundException e) {
            logger.warn("LimboAPI not found in classpath. Make sure LimboAPI plugin is installed.");
        } catch (Exception e) {
            logger.error("Error initializing LimboAPI integration: {}", e.getMessage(), e);
        }
    }

    /**
     * Handle proxy shutdown
     */
    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        logger.info("PyrodactylPower plugin shutting down...");
        
        if (limboManager != null) {
            limboManager.shutdown();
        }
        
        if (autoStopManager != null) {
            autoStopManager.shutdown();
        }
    }

    private void registerCommands() {
        CommandManager commandManager = proxyServer.getCommandManager();
        PyropowerCommand commandHandler = new PyropowerCommand(api, proxyServer);

        // Build the brigadier command structure
        LiteralArgumentBuilder<CommandSource> node = LiteralArgumentBuilder
                .<CommandSource>literal("pyropower")
                .requires(source -> source.hasPermission("pyropower.admin"));

        // Add action as a required argument
        RequiredArgumentBuilder<CommandSource, String> actionArg = RequiredArgumentBuilder
                .<CommandSource, String>argument("action", StringArgumentType.word())
                .suggests((context, builder) -> {
                    builder.suggest("start");
                    builder.suggest("stop");
                    builder.suggest("restart");
                    builder.suggest("kill");
                    return builder.buildFuture();
                });

        // Add server ID as a required argument
        actionArg.then(RequiredArgumentBuilder
                .<CommandSource, String>argument("serverId", StringArgumentType.word())
                .executes(context -> {
                    String action = StringArgumentType.getString(context, "action");
                    String serverId = StringArgumentType.getString(context, "serverId");
                    commandHandler.execute(context.getSource(), new String[]{action, serverId});
                    return Command.SINGLE_SUCCESS;
                }));

        node.then(actionArg);

        // Register the command
        BrigadierCommand brigadierCommand = new BrigadierCommand(node.build());
        commandManager.register(brigadierCommand);

        logger.info("Registered /pyropower command");
    }
}
