# LimboAPI Integration Guide

## Overview

PyrodactylPower now includes advanced integration with **LimboAPI**, a Velocity plugin that allows you to create void-like "limbo" worlds where players can wait while their destination servers are starting.

## Features

### 1. **Player Limbo System**
When a player attempts to join an offline server, instead of being disconnected, they are sent to a limbo world while the server starts up automatically.

**Benefits:**
- No disconnection experience for players
- Transparent server startup process
- Better user experience on dynamic networks

### 2. **Server Auto-Stop**
Servers that have no players connected for a configurable duration are automatically stopped to save resources.

**Features:**
- Monitors player counts on each server
-Auto-stops idle servers after specified delay
- Immediately cancels auto-stop when players connect
- Configurable delay period

### 3. **Server Status Checking**
Real-time monitoring of server states through the Pyrodactyl API.

**Capabilities:**
- Detects when servers come online
- Automatically transfers players from limbo to active servers
- Caches status for performance

## Installation & Setup

### Requirements

1. **LimboAPI Plugin**
   - Download: https://github.com/Elytrium/LimboAPI
   - Install in your Velocity plugins folder
   - Restart Velocity

2. **PyrodactylPower Plugin**
   - Version: 1.0-SNAPSHOT with LimboAPI support
   - Install `target/pyrodactyl-power-1.0-SNAPSHOT.jar` in plugins folder

### Configuration

Edit `plugins/pyrodactyl-power/pyrodactyl-power.json`:

```json
{
  "api_url": "https://your-pyrodactyl-instance.com",
  "api_key": "your-api-key-here",
  "limbo_enabled": true,
  "server_check_interval_ms": 5000,
  "max_wait_time_ms": 300000,
  "auto_stop_delay_ms": 300000,
  "auto_stop_enabled": true
}
```

### Configuration Options

| Option | Type | Default | Description |
|--------|------|---------|-------------|
| `api_url` | String | - | Pyrodactyl panel URL |
| `api_key` | String | - | Pyrodactyl API key |
| `limbo_enabled` | Boolean | true | Enable LimboAPI features |
| `server_check_interval_ms` | Long | 5000 | How often to check server status (ms) |
| `max_wait_time_ms` | Long | 300000 | Maximum time to wait in limbo (5 min) |
| `auto_stop_delay_ms` | Long | 300000 | Idle time before auto-stop (5 min) |
| `auto_stop_enabled` | Boolean | true | Enable auto-stop feature |

## How It Works

### Player Join Flow

```
Player joins → Velocity checks server status
           ↓
    IF server is online:
           ↓
    Player connects normally
           ↓
    Auto-stop timer is cancelled
           
    IF server is offline AND limbo_enabled:
           ↓
    Pyrodactyl API starts server
           ↓
    Player is sent to limbo world
           ↓
    Background checker polls server status
           ↓
    Server comes online
           ↓
    Player is transferred to server
           ↓
    Limbo connection is closed
```

### Auto-Stop Flow

```
Server has players → Auto-stop timer cancelled

Player disconnects → Check player count
           ↓
    IF count = 0:
           ↓
    Schedule server stop after delay
           ↓
    IF another player joins before delay:
           ↓
    Cancel scheduled stop
           
    IF delay expires:
           ↓
    Server is stopped via Pyrodactyl API
```

## Limbo World Experience

### What Players See in Limbo

- **Environment**: Void world (no blocks, no damage)
- **Game Mode**: Adventure mode (can't build or destroy)
- **Messages**: Status messages about server startup progress
- **Chat**: Limited functionality (mainly status updates)

### Limbo Message Examples

When sent to limbo:
```
Server is starting... (server_id)
```

When transferred to real server:
```
✓ Connected to (server_id)
```

When timeout occurs:
```
Server startup timeout (300s)
```

## Monitoring & Logs

### Console Output Examples

**Server startup:**
```
[INFO] Server abc123de is offline, starting server for player PlayerName
[INFO] Started server abc123de for player PlayerName
[INFO] Player PlayerName sent to limbo, waiting for server abc123de
```

**Player transferred:**
```
[INFO] Server abc123de is online, transferring player PlayerName
[INFO] Player PlayerName transferred to server abc123de
```

**Auto-stop initiated:**
```
[INFO] Scheduled auto-stop for idle server abc123de in 300 seconds
[INFO] Successfully auto-stopped server: abc123de
```

**Auto-stop cancelled:**
```
[INFO] Cancelled auto-stop for server abc123de due to player connection
```

## Common Scenarios

### Scenario 1: Player Joins Empty Hub

1. Player tries to connect to offline hub server
2. Hub is immediately started via Pyrodactyl API
3. Player is placed in limbo for ~15-30 seconds
4. Hub comes online, player is transferred
5. Player experiences seamless connection

### Scenario 2: Multiple Players Waiting

1. Two players join offline server simultaneously
2. Both are sent to limbo
3. Server starts and comes online
4. Both players are transferred together
5. Chat messages show "Player1 and Player2 connected!"

### Scenario 3: Automatic Resource Cleanup

1. Server had 5 players, all disconnect
2. Auto-stop timer begins (5 minutes)
3. No new players connect during this time
4. Server is automatically stopped after 5 minutes
5. Resources are freed on Pyrodactyl panel
6. CPU/RAM usage drops

## Troubleshooting

### "LimboAPI is not available"

**Problem**: Log shows this warning on startup

**Solutions**:
1. Verify LimboAPI plugin is installed in plugins folder
2. Check LimboAPI loads before PyrodactylPower
3. Verify LimboAPI is compatible with your Velocity version
4. Check console for LimboAPI startup errors

### Players Not Sent to Limbo

**Problem**: Players are disconnected instead of going to limbo

**Solutions**:
1. Check `limbo_enabled` is set to `true` in config
2. Verify LimboAPI is running
3. Check Velocity console logs for errors
4. Ensure sufficient memory for limbo world creation

### Auto-Stop Not Working

**Problem**: Idle servers are not being stopped

**Solutions**:
1. Check `auto_stop_enabled` is set to `true`
2. Verify `auto_stop_delay_ms` is set correctly
3. Check that servers actually have 0 players
4. Verify API key has server power permissions
5. Check Velocity console for auto-stop logs

### Players Timeout in Limbo

**Problem**: "Server startup timeout" message appears

**Solutions**:
1. Check `max_wait_time_ms` setting (default 5 minutes)
2. Verify server is actually starting in Pyrodactyl
3. Check network connectivity to Pyrodactyl panel
4. Increase timeout if servers take longer to start
5. Check `server_check_interval_ms` isn't too large

## Performance Considerations

### Resource Usage

- **Memory**: Each limbo world uses ~20-50 MB
- **CPU**: Minimal impact (background threads)
- **Network**: One API call per server status check
- **Disk**: No impact

### Optimization Tips

1. **Increase check interval** for lower API calls:
   ```json
   "server_check_interval_ms": 10000  // Check every 10 seconds instead of 5
   ```

2. **Decrease max wait time** if servers start quickly:
   ```json
   "max_wait_time_ms": 120000  // 2 minutes instead of 5
   ```

3. **Adjust auto-stop delay**:
   ```json
   "auto_stop_delay_ms": 600000  // 10 minutes if frequent restarts
   ```

## Advanced Configuration Examples

### Fast-Starting Network

For networks where servers start within 30 seconds:

```json
{
  "limbo_enabled": true,
  "server_check_interval_ms": 2000,
  "max_wait_time_ms": 60000,
  "auto_stop_delay_ms": 120000,
  "auto_stop_enabled": true
}
```

### Slow-Starting Network 

For networks where servers take 2-3 minutes:

```json
{
  "limbo_enabled": true,
  "server_check_interval_ms": 10000,
  "max_wait_time_ms": 600000,
  "auto_stop_delay_ms": 900000,
  "auto_stop_enabled": true
}
```

### Limbo Disabled, Auto-Stop Only

To use only the auto-stop feature without limbo:

```json
{
  "limbo_enabled": false,
  "auto_stop_delay_ms": 300000,
  "auto_stop_enabled": true
}
```

## Future Enhancements

Planned features for future versions:

- [ ] Custom limbo world schematics
- [ ] Per-server custom wait timeouts
- [ ] Player notification messages (with MiniMessage support)
- [ ] Auto-restart thresholds
- [ ] Graceful shutdown warnings before auto-stop
- [ ] Statistics and monitoring dashboard

## Support & Issues

If you experience issues:

1. **Check logs**: Look for error messages in console
2. **Verify setup**: Ensure LimboAPI is installed
3. **Test API**: Verify Pyrodactyl API is accessible
4. **Check permissions**: Ensure API key has required permissions
5. **Review config**: Verify configuration file is valid JSON

## Related Documentation

- [Main README](README.md) - Core plugin documentation
- [CONFIGURATION.md](CONFIGURATION.md) - API configuration details
- [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) - Command examples
- [LimboAPI GitHub](https://github.com/Elytrium/LimboAPI) - Official LimboAPI docs

---

**Version**: 1.0-SNAPSHOT  
**LimboAPI Support**: Yes  
**Last Updated**: May 2, 2026
