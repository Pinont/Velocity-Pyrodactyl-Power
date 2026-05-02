# PyrodactylPower Configuration Guide

## Configuration File Location

After the first run, the configuration file will be created at:
```
plugins/pyrodactyl-power/config.yml
```

The plugin automatically creates a default configuration with all settings if the file doesn't exist.

## Configuration Format

PyrodactylPower uses **YAML format** for configuration (not JSON). See [YAML_CONFIGURATION.md](YAML_CONFIGURATION.md) for detailed YAML syntax and examples.

### `api_url` (required)

The base URL of your Pyrodactyl panel instance.

**Format:**
```yaml
api_url: https://panel.example.com
```

**Important:**
- Must include the protocol (`https://` or `http://`)
- Remove trailing slashes (the plugin handles this automatically)
- Must be the root URL of your Pyrodactyl instance
- The plugin will add `/api/client/servers/{id}/power` automatically

**Examples:**
- ✅ `https://panel.example.com`
- ✅ `https://panel.example.com:8443`
- ❌ `https://panel.example.com/` (trailing slash)
- ❌ `panel.example.com` (missing protocol)
- ❌ `http://panel.example.com` (should use HTTPS)

### `api_key` (required)

Your Pyrodactyl API token with server power management permissions.

**Format:**
```yaml
api_key: eyJ0eXAiOiJKV1QiLCJhbGc...
```

**How to Generate:**

1. Log in to your Pyrodactyl panel as an admin
2. Go to **Manage** → **Account Settings**
3. Click on **API Tokens** (or **API Credentials**)
4. Click **Create New Token** or **Generate New Token**
5. Give it a descriptive name (e.g., "Velocity Power Control")
6. Set the following permissions:
   - ✅ `server:power:start`
   - ✅ `server:power:stop`
   - ✅ `server:power:restart`
   - ✅ `server:power:kill`
7. Click **Create Token** or **Generate**
8. Copy the entire token (it's a long string)
9. Paste it into your configuration file

**Important Security Notes:**
- **Never** share your API key with others
- Treat it like a password
- Store it securely
- Regenerate it if you suspect it's been compromised
- Keep backups of your Pyrodactyl panel backups

## Complete Configuration Example

```yaml
# PyrodactylPower Configuration File
# Format: YAML

# Pyrodactyl API
api_url: https://panel.example.com
api_key: eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...

# LimboAPI Configuration
limbo_enabled: true
server_check_interval_ms: 5000
max_wait_time_ms: 300000

# Auto-Stop Configuration
auto_stop_delay_ms: 300000
auto_stop_enabled: true
```

## Verifying Your Configuration

After configuring your API credentials:

1. Check the Velocity console for log messages
2. Look for: "PyrodactylPower plugin initialized successfully!"
3. If you see a warning about invalid configuration:
   - Check that `api_url` and `api_key` are not the placeholder values
   - Verify the YAML formatting is correct
   - Use an online YAML validator (https://www.yamllint.com/)

## Advanced Configuration Tips

### Using Environment Variables (Future Enhancement)

Currently not supported, but could be added in future versions.

### Multiple Panelss (Future Enhancement)

The current version supports one Pyrodactyl instance per Velocity proxy.
To use multiple instances, you would need:
- Multiple Velocity proxies (one per Pyrodactyl instance)
- Or a future version supporting multiple configurations

### Network Considerations

- **Firewall**: Ensure your Velocity proxy can reach your Pyrodactyl instance
- **DNS**: Verify the `api_url` domain resolves correctly
- **SSL/TLS**: Use HTTPS; HTTP is not recommended for security reasons
- **Proxy**: If you're behind a proxy, configure it at the system/network level

## Troubleshooting Configuration Issues

### Invalid Configuration File

**Error:** "PyrodactylPower is not configured properly!"

**Solutions:**
1. Verify the JSON syntax (check for missing commas, quotes)
2. Use an online JSON validator
3. Ensure `api_url` and `api_key` are not default placeholder values
4. Restart Velocity completely

### API Connection Failures

**Error:** "Failed to send power command to server"

**Check:**
1. Verify the `api_url` is correct and accessible
2. Test the URL in a browser (you should see a 404 or error page)
3. Verify the `api_key` is correct (regenerate if unsure)
4. Check network connectivity: `ping panel.example.com`
5. Check firewall rules allow outbound HTTPS connections

### Invalid API Key

**Symptoms:** All commands fail with HTTP 401/403 errors

**Solutions:**
1. Regenerate the API key in your Pyrodactyl panel
2. Verify you have the correct permissions set
3. Ensure the token hasn't expired
4. Copy the entire token without extra spaces

### Server ID Not Found

**Error:** Response with no specific error (just fails)

**Solutions:**
1. Verify the server ID is numeric and correct
2. Check the server exists in your Pyrodactyl panel
3. Ensure the API key has permission to access that server
4. Log into the Pyrodactyl panel to verify server ID in the URL

## Common Configuration Mistakes

1. **Forgetting the protocol**: `panel.example.com` instead of `https://panel.example.com`
2. **Including trailing slash**: `https://panel.example.com/` (remove it)
3. **Incomplete API key**: Copying only part of the token
4. **Default placeholder values**: Leaving "your-api-key-here" as the actual value
5. **HTTP instead of HTTPS**: Security risk and often blocked
6. **Typos in the URL**: Double-check domain spelling

## Support

If you're experiencing configuration issues:

1. Check the Velocity console for error messages
2. Verify your Pyrodactyl API credentials
3. Test the URL in a browser
4. Check firewall/network settings
5. Refer to the main README.md for more details




