package com.github.pinont.pyrodactylPower;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/**
 * Command handler for Pyrodactyl power commands
 */
public class PyropowerCommand {

    private final PyrodactylAPI api;
    private final ProxyServer proxyServer;

    public PyropowerCommand(PyrodactylAPI api, ProxyServer proxyServer) {
        this.api = api;
        this.proxyServer = proxyServer;
    }

    public void execute(CommandSource source, String[] args) {
        if (!source.hasPermission("pyropower.admin")) {
            source.sendMessage(Component.text("You don't have permission to use this command!")
                    .color(NamedTextColor.RED));
            return;
        }

        if (args.length < 2) {
            sendUsage(source);
            return;
        }

        String action = args[0].toLowerCase();
        String serverId = args[1];

        boolean success = false;
        String actionName = "";

        switch (action) {
            case "start":
                success = api.startServer(serverId);
                actionName = "started";
                break;
            case "stop":
                success = api.stopServer(serverId);
                actionName = "stopped";
                break;
            case "restart":
                success = api.restartServer(serverId);
                actionName = "restarted";
                break;
            case "kill":
                success = api.killServer(serverId);
                actionName = "killed";
                break;
            default:
                sendInvalidAction(source, action);
                return;
        }

        if (success) {
            source.sendMessage(Component.text("✓ Server " + actionName + " successfully: " + serverId)
                    .color(NamedTextColor.GREEN));
        } else {
            source.sendMessage(Component.text("✗ Failed to " + action + " server: " + serverId)
                    .color(NamedTextColor.RED));
        }
    }

    private void sendUsage(CommandSource source) {
        source.sendMessage(Component.text("Usage: /pyropower <start|stop|restart|kill> <serverId>")
                .color(NamedTextColor.YELLOW));
    }

    private void sendInvalidAction(CommandSource source, String action) {
        source.sendMessage(Component.text("Unknown action: " + action)
                .color(NamedTextColor.RED));
        sendUsage(source);
    }
}

