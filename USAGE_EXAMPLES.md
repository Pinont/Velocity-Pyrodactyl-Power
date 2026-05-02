# PyrodactylPower - Usage Examples

## Power Control Commands

### Starting a Server

```
/pyropower start 12345678
```

**Response on success:**
```
✓ Server started successfully: 12345678
```

**Response on failure:**
```
✗ Failed to start server: 12345678
```

### Stopping a Server

```
/pyropower stop 12345678
```

Initiates a graceful shutdown. Players will receive a shutdown message.

### Restarting a Server

```
/pyropower restart 12345678
```

Restarts the server with a graceful shutdown followed by automatic startup.

### Force Killing a Server

```
/pyropower kill 12345678
```

⚠️ **Warning**: This immediately terminates the server without warning players. Players may lose progress. Use only when necessary.

## Permission Examples

### LuckPerms Permission Setup

Give permission to a single user:
```
/lp user <username> permission set pyropower.admin true
```

Give permission to a group:
```
/lp group <groupname> permission set pyropower.admin true
```

Verify a user has the permission:
```
/lp user <username> permission check pyropower.admin
```

Remove permission from a user:
```
/lp user <username> permission unset pyropower.admin
```

### Other Permission Plugins (PermissionsEx, Essentials, etc.)

Consult your specific permission plugin's documentation for the exact syntax.

## Real-World Scenarios

### Scenario 1: Emergency Server Restart

Your survival server is running low on memory and needs a restart.

1. Announce to players: "Server restarting in 5 minutes for maintenance"
2. Wait for players to log off
3. In console or as admin:
   ```
   /pyropower restart 98765432
   ```
4. Server will gracefully shut down and restart
5. Broadcast to players: "Server is back online!"

### Scenario 2: Starting a New Game Mode Server

You're opening a new Creative mode server for your community.

1. Your new server is provisioned in Pyrodactyl with ID `11111111`
2. Execute the startup command:
   ```
   /pyropower start 11111111
   ```
3. Verify the server started in Pyrodactyl panel
4. Announce the server address: `creative.your-network.com`

### Scenario 3: Stopping a Server for Maintenance

A minigames server needs plugin updates.

1. Kick all players: `/kick @a Server going down for maintenance`
2. Stop the server:
   ```
   /pyropower stop 22222222
   ```
3. Update plugins via Pyrodactyl
4. Restart the server:
   ```
   /pyropower start 22222222
   ```

### Scenario 4: Multiple Server Management

Managing a network with 5 game servers:

```
Survival Server:     /pyropower restart 10001
Creative Server:     /pyropower restart 10002
Minigames Server:    /pyropower restart 10003
Hub Server:          /pyropower restart 10004
Events Server:       /pyropower restart 10005
```

You can run these commands in sequence through console or via a command queue.

## Macro/Script Examples

### Bash Script - Restart All Servers

Create a script to send commands to Velocity:

```bash
#!/bin/bash

# Send restart commands to Velocity via RCON or console
SERVERS=(10001 10002 10003 10004 10005)

for server in "${SERVERS[@]}"; do
    echo "Restarting server $server..."
    # Using Velocity's say command or RCON interface
    # This depends on your RCON setup
    sleep 5
done
```

### Python Example - Monitor Server States

```python
import requests
import time

PANEL_URL = "https://panel.example.com"
API_KEY = "your-api-key"

def check_server_power_state(server_id):
    """Check if a server is running"""
    headers = {
        "Authorization": f"Bearer {API_KEY}",
        "Accept": "application/json"
    }
    
    response = requests.get(
        f"{PANEL_URL}/api/client/servers/{server_id}",
        headers=headers
    )
    
    if response.status_code == 200:
        data = response.json()
        is_running = data.get('attributes', {}).get('is_node_under_maintenance', False)
        return is_running
    return None

# Check if server 12345678 is running
status = check_server_power_state("12345678")
print(f"Server running: {status}")
```

## Command Output Examples

### Success Responses

#### Start Command Success
```
User: /pyropower start 12345678
Server: ✓ Server started successfully: 12345678
```

#### Stop Command Success
```
User: /pyropower stop 12345678
Server: ✓ Server stopped successfully: 12345678
```

#### Restart Command Success
```
User: /pyropower restart 12345678
Server: ✓ Server restarted successfully: 12345678
```

### Error Responses

#### Invalid Action
```
User: /pyropower invalid_action 12345678
Server: Unknown action: invalid_action
Usage: /pyropower <start|stop|restart|kill> <serverId>
```

#### Missing Arguments
```
User: /pyropower
Server: Usage: /pyropower <start|stop|restart|kill> <serverId>
```

#### Permission Denied
```
User: /pyropower start 12345678
Server: You don't have permission to use this command!
```

#### API Connection Error
```
User: /pyropower start 12345678
Server: ✗ Failed to start server: 12345678
```

(Check console logs for detailed error information)

## Server ID Location Reference

Finding your server ID in different Pyrodactyl versions:

### Pyrodactyl Admin Panel
1. Log in as administrator
2. Click "Servers"
3. Click on your server
4. Look at the URL: `https://panel.example.com/admin/servers/**12345678**`
5. The ID is the number at the end

### Pyrolysis Client Panel
1. Log in with your account
2. Click on your server
3. Look at the URL: `https://panel.example.com/server/**12345678**`
4. The ID is the number at the end

## Troubleshooting Command Issues

### Command Not Recognized

**Problem**: `/pyropower` says "Unknown command"

**Solutions**:
1. Verify the plugin loaded: Check console for "PyrodactylPower plugin initialized"
2. Verify permissions are set: You should have `pyropower.admin`
3. Check the exact command: Must be `/pyropower`, not `/pyro` or `/power`
4. Restart Velocity

### Command Shows No Response

**Problem**: Nothing happens when you run the command

**Solution**:
1. Check server ID is correct
2. Check Velocity console for error messages
3. Verify API configuration is correct
4. Test network connectivity to Pyrodactyl panel

### "Invalid Server ID" Errors

**Problem**: Command fails saying server doesn't exist

**Solutions**:
1. Verify the numeric ID is correct
2. Confirm the server exists in Pyrodactyl
3. Ensure the server is visible to your API key's account/token
4. Check for typos in the ID

## Performance Notes

### Response Times
- Local network: Typically 0.5-1 second
- Remote connection: Typically 1-3 seconds
- Poor connectivity: May take 5-10 seconds
- Timeout: If no response after 10 seconds, check connectivity

### Rate Limiting
- No built-in rate limiting in the plugin
- Check your Pyrodactyl instance for API rate limits
- Avoid sending too many commands rapidly

### Concurrent Commands
- Plugin supports multiple commands
- Each command is processed asynchronously
- No blocking of proxy operations

## Best Practices

### 1. **Announce Maintenance**
Always warn players before stopping/restarting servers:
```
/say Server maintenance in 5 minutes! Save your work!
/say [Pause] Server maintenance in 30 seconds! [Pause]
```

### 2. **Use Graceful Stop**
Use `stop` instead of `kill` when possible:
- `stop`: Graceful, saves player data
- `kill`: Immediate, may lose data

### 3. **Monitor the Process**
After sending a command:
1. Wait a few seconds
2. Check Pyrodactyl panel for status
3. Verify players are connected

### 4. **Document Server IDs**
Keep a reference document:
```
Survival:     10001
Creative:     10002
Minigames:    10003
Hub:          10004
Events:       10005
```

### 5. **Test First**
Before running on production:
1. Test with a message server
2. Verify the command works
3. Check console logs
4. Then run on main servers

## Advanced Usage Patterns

### Admin Command Hotkey
Ask your tech team to set up a custom command in your permission plugin that runs common sequences:
```
/restart-all
/stop-all
/emergency-stop
```

### Monitoring Dashboard
Integrate with your monitoring system to:
- Automatically restart failed servers
- Display server status
- Log all power commands

### Scheduled Restarts
Use a scheduler with Velocity:
- Daily restarts at off-peak hours
- Weekly full network restarts
- Monthly maintenance windows

## Integration with Other Tools

### Discord Bot Integration
Create a Discord bot that controls servers:
```
!restart-server survival
!stop-server creative
!start-server events
```

The bot would then execute Velocity commands.

### Web Dashboard
Create a web interface where server admins can:
- View server status
- Send power commands
- Monitor player counts
- Track command history

## Support and Troubleshooting

For command-specific issues:
1. Check server ID format (must be numeric)
2. Verify API credentials in configuration
3. Check Velocity console logs
4. Refer to README.md for detailed troubleshooting
5. Check Pyrodactyl panel to verify server exists

For more help, see the comprehensive documentation at README.md and CONFIGURATION.md.
