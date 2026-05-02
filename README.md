# PyrodactylPower

A Minecraft Velocity proxy plugin that allows you to control your Pyrodactyl game servers directly from in-game commands using the Pyrodactyl API, with optional LimboAPI integration for seamless server startup experiences.

## Features

- ✅ Start Pyrodactyl servers remotely via in-game commands
- ✅ Stop Pyrodactyl servers remotely via in-game commands
- ✅ Restart Pyrodactyl servers remotely via in-game commands
- ✅ Force kill Pyrodactyl servers via in-game commands
- ✅ **[NEW] LimboAPI Integration** - Send players to limbo while servers start
- ✅ **[NEW] Auto-Stop Idle Servers** - Automatically stop empty servers
- ✅ **[NEW] Real-time Server Status Checking** - Monitor server states
- ✅ Permission-based access control
- ✅ Easy configuration with JSON config file
- ✅ Asynchronous API requests for non-blocking operation
- ✅ Support for multiple server IDs

## Requirements

- Minecraft Velocity Proxy (3.5.0 or higher)
- Java 21+
- Pyrodactyl API credentials (API URL and API Key)
- Optional: **LimboAPI** plugin (for limbo and auto-stop features)

## LimboAPI Integration (Optional but Recommended)

### What is LimboAPI?

LimboAPI is a Velocity plugin that allows you to create void worlds where players can wait. PyrodactylPower uses this to provide a seamless experience when servers are starting.

### LimboAPI Features in PyrodactylPower

- **Player Limbo**: When a player tries to join an offline server, they're sent to a limbo world while the server starts automatically
- **Auto-Stop**: Idle servers (with no players) are automatically stopped after a configurable delay
- **Status Monitoring**: Real-time checking of server states
- **Seamless Transfers**: Players are automatically moved to the server when it comes online

### LimboAPI Setup

1. Download LimboAPI from: https://github.com/Elytrium/LimboAPI
2. Place in Velocity `plugins/` folder
3. Restart Velocity
4. Enable in PyrodactylPower config: `"limbo_enabled": true`

**For detailed information, see [LIMBOAPI_INTEGRATION.md](LIMBOAPI_INTEGRATION.md)**

## Installation

1. Download the latest release of `pyrodactyl-power.jar`
2. Place it in your Velocity proxy's `plugins` directory
3. Restart your Velocity proxy or reload the plugin
4. The plugin will create a default configuration file at `plugins/pyrodactyl-power/pyrodactyl-power.json`
5. Edit the configuration file with your Pyrodactyl API credentials
6. Restart your Velocity proxy for changes to take effect

## Configuration

After the plugin creates the configuration file, edit `plugins/pyrodactyl-power/pyrodactyl-power.json`:

```json
{
  "api_url": "https://your-pyrodactyl-instance.com",
  "api_key": "your-api-key-here"
}
```

### Configuration Options

- **api_url**: The URL of your Pyrodactyl instance (e.g., `https://panel.example.com`)
- **api_key**: Your Pyrodactyl API key with server power permissions

### How to Get Your Pyrodactyl API Key

1. Log in to your Pyrodactyl panel
2. Go to **Account Settings** → **API Tokens**
3. Create a new API token with the following permissions:
   - `server:power:start`
   - `server:power:stop`
   - `server:power:restart`
   - `server:power:kill`
4. Copy the generated token and paste it into the config file

## Usage

### Command Syntax

```
/pyropower <action> <server_id>
```

### Supported Actions

- `start` - Start the server
- `stop` - Stop the server gracefully
- `restart` - Restart the server
- `kill` - Force kill the server (use with caution)

### Examples

```
/pyropower start 12345678
/pyropower stop 12345678
/pyropower restart 12345678
/pyropower kill 12345678
```

### Finding Your Server ID

1. Log in to your Pyrodactyl panel
2. Navigate to the server you want to control
3. The server ID is visible in the URL: `https://your-panel.com/admin/servers/**12345678**`
4. Use the numeric ID in the commands

## Permissions

The plugin uses the following permission node:

- `pyropower.admin` - Allows players to use all `/pyropower` commands

### LuckPerms Example

```
/lp user <username> permission set pyropower.admin true
```

### Other Permission Plugins

Check your permission plugin's documentation and assign the `pyropower.admin` permission to the desired users or groups.

## API Integration

The plugin communicates with the Pyrodactyl API using the following endpoint:

```
POST /api/client/servers/{server_id}/power
Authorization: Bearer {api_key}
Content-Type: application/json

{
  "signal": "start|stop|restart|kill"
}
```

## Troubleshooting

### Configuration not valid error

This means either:
1. The configuration file hasn't been edited yet
2. The `api_url` or `api_key` fields are still set to their default placeholder values
3. The configuration file is malformed JSON

**Solution**: Edit `plugins/pyrodactyl-power/pyrodactyl-power.json` and fill in your actual Pyrodactyl URL and API key.

### "Failed to send power command" message

This could be caused by:
1. Invalid API key
2. Incorrect Pyrodactyl URL
3. Server ID doesn't exist
4. API key doesn't have required permissions
5. Network connectivity issues

**Solutions**:
- Verify your API key is correct
- Ensure the Pyrodactyl URL is accessible
- Check the server ID in your Pyrodactyl panel
- Verify the API token has the required permissions
- Check your network connection to the Pyrodactyl instance

### Plugin not loading

This could be caused by:
1. Missing dependencies
2. Java version mismatch
3. Plugin already loaded

**Solutions**:
- Ensure you're using Java 21 or higher
- Check that all required dependencies are available
- Restart the Velocity proxy completely (not just reload)

## Building from Source

```bash
git clone https://github.com/yourusername/pyrodactyl-power.git
cd pyrodactyl-power
mvn clean package
```

The compiled JAR will be located at `target/pyrodactyl-power-1.0-SNAPSHOT.jar`

## Dependencies

The plugin uses the following libraries:
- **Velocity API** - For plugin framework and Minecraft server integration
- **Mojang Brigadier** - For command parsing and execution
- **Apache HttpClient** - For making HTTP requests to Pyrodactyl API
- **Google Gson** - For JSON parsing and serialization

All dependencies are automatically managed by Maven and bundled into the JAR.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues, feature requests, or contributions, please visit the GitHub repository.

## Changelog

### Version 1.0.0
- Initial release
- Support for start, stop, restart, and kill commands
- JSON configuration file
- Permission-based access control
- Async API requests

## Notes

- The plugin logs all API requests to the Velocity console
- API requests are asynchronous and won't block the proxy
- The plugin validates server IDs and signals before making API requests
- Configuration is validated on startup; invalid configurations will prevent the plugin from loading

## Security Considerations

1. **API Key Security**: Keep your API key confidential. It grants control over your servers.
2. **Network Security**: Use HTTPS for your Pyrodactyl instance (https://, not http://)
3. **Permission Management**: Only grant `pyropower.admin` permission to trusted users
4. **Rate Limiting**: Be mindful of the API rate limits on your Pyrodactyl instance
5. **Firewall**: Ensure your Velocity proxy can reach your Pyrodactyl instance

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.


