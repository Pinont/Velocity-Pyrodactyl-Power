# YAML Configuration Guide

## Migration from JSON to YAML

PyrodactylPower now uses **YAML** format for configuration instead of JSON. This provides better readability and commenting support.

## Configuration File Location

```
plugins/pyrodactyl-power/config.yml
```

The configuration file is automatically created on the first run if it doesn't exist.

## Default Configuration

When the plugin starts for the first time, it creates a default `config.yml` with the following content:

```yaml
# PyrodactylPower Configuration File
# Documentation: https://github.com/pinont/pyrodactyl-power

# Pyrodactyl API Configuration
api_url: https://your-pyrodactyl-instance.com
api_key: your-api-key-here

# LimboAPI Features
limbo_enabled: true
server_check_interval_ms: 5000
max_wait_time_ms: 300000

# Auto-Stop Configuration
auto_stop_delay_ms: 300000
auto_stop_enabled: true
```

## Configuration Options

### Pyrodactyl API

#### `api_url`
- **Type**: String
- **Required**: Yes
- **Example**: `https://panel.example.com`
- **Description**: The base URL of your Pyrodactyl panel instance
- **Important**: Must include protocol (https://) and should not have trailing slash

#### `api_key`
- **Type**: String  
- **Required**: Yes
- **Example**: `eyJ0eXAiOiJKV1QiLCJhbGc...`
- **Description**: Your Pyrodactyl API token with server power management permissions
- **Security**: Keep this value private and secure!

### LimboAPI Features

#### `limbo_enabled`
- **Type**: Boolean
- **Default**: `true`
- **Values**: `true` or `false`
- **Description**: Enable/disable LimboAPI integration features
- **Note**: Requires LimboAPI plugin to be installed

#### `server_check_interval_ms`
- **Type**: Integer (milliseconds)
- **Default**: `5000`
- **Range**: 1000 - 60000 (recommended)
- **Description**: How often to check if servers are online
- **Performance Tips**:
  - Lower values (1000-2000): More responsive, more API calls
  - Higher values (10000-60000): Fewer API calls, slower responses

#### `max_wait_time_ms`
- **Type**: Integer (milliseconds)
- **Default**: `300000` (5 minutes)
- **Range**: 30000 - 900000 (recommended)
- **Description**: Maximum time for players to wait in limbo before timing out
- **Use Cases**:
  - Slow servers (2-3 min startup): 300000-600000
  - Fast servers (<30 sec startup): 60000-120000

### Auto-Stop Configuration

#### `auto_stop_delay_ms`
- **Type**: Integer (milliseconds)
- **Default**: `300000` (5 minutes)
- **Range**: 60000 - 1800000
- **Description**: Idle time before automatically stopping a server
- **Optimization**:
  - Busy networks: 600000-1200000 (10-20 minutes)
  - Quiet networks: 120000-300000 (2-5 minutes)

#### `auto_stop_enabled`
- **Type**: Boolean
- **Default**: `true`
- **Values**: `true` or `false`
- **Description**: Enable/disable automatic server stopping

## Configuration Examples

### Fast Network (Servers start quickly)

For networks where servers typically start within 30 seconds:

```yaml
api_url: https://panel.example.com
api_key: your-api-key

limbo_enabled: true
server_check_interval_ms: 2000    # Check every 2 seconds
max_wait_time_ms: 60000           # 1 minute timeout

auto_stop_delay_ms: 120000        # 2 minutes idle
auto_stop_enabled: true
```

### Slow Network (Servers take 2-3 minutes)

For networks where servers take longer to start:

```yaml
api_url: https://panel.example.com
api_key: your-api-key

limbo_enabled: true
server_check_interval_ms: 10000   # Check every 10 seconds
max_wait_time_ms: 600000          # 10 minute timeout

auto_stop_delay_ms: 900000        # 15 minutes idle
auto_stop_enabled: true
```

### Limbo Disabled (Auto-stop only)

To use only the auto-stop feature without limbo:

```yaml
api_url: https://panel.example.com
api_key: your-api-key

limbo_enabled: false
auto_stop_delay_ms: 300000
auto_stop_enabled: true
```

### Development Environment (No auto-stop)

```yaml
api_url: https://panel.dev.example.com
api_key: dev-api-key

limbo_enabled: true
server_check_interval_ms: 5000
max_wait_time_ms: 300000

auto_stop_enabled: false          # Keep servers running
```

## YAML Syntax Guide

### Basic Rules

1. **Key-Value Pairs**: `key: value`
2. **Don't use quotes** for simple values like strings and numbers
3. **Case-sensitive**: `api_url` ≠ `API_URL`
4. **Comments**: Lines starting with `#`
5. **Indentation**: Use spaces only (not tabs)

### Examples

```yaml
# String values
api_url: https://panel.example.com

# Integer values
server_check_interval_ms: 5000

# Boolean values
limbo_enabled: true

# Comments
# This is a comment explaining the setting below
auto_stop_enabled: true
```

## Validation

When the plugin starts, it validates the configuration:

- ✅ File exists and is readable
- ✅ YAML format is valid
- ✅ Required fields are present (api_url, api_key)
- ✅ Values are not set to placeholder data

**Console Output Examples:**

Success:
```
[INFO] PyrodactylPower configuration loaded successfully
[INFO] API URL: https://panel.example.com
```

Error:
```
[WARN] PyrodactylPower is not configured properly!
[WARN] Please edit the configuration file at: plugins/pyrodactyl-power/config.yml
```

## Editing the Configuration

### Using a Text Editor

Any plain text editor works:
- VS Code
- Sublime Text
- Notepad
- nano
- vim

### Important Notes

1. Always use **plain text** format (not Word or similar)
2. Save as UTF-8 encoding (most editors do this by default)
3. No `.txt` extension - must be `.yml`
4. After editing, **restart Velocity** for changes to take effect

### Common Mistakes to Avoid

❌ **Wrong**:
```yaml
api_url: "https://panel.example.com"  # Don't use quotes
api-url: https://panel.example.com    # Don't use hyphens
api_url= https://panel                # Don't use =
```

✅ **Correct**:
```yaml
api_url: https://panel.example.com
```

## Troubleshooting

### "Error reading configuration file"

**Cause**: YAML syntax error

**Solution**:
1. Check for typos in key names
2. Verify colons (`:`) are followed by space
3. Use an online YAML validator to check syntax
4. Try copying from `config.yml.example`

### "Configuration not loaded"

**Cause**: File permissions or location issue

**Solution**:
1. Verify file is at: `plugins/pyrodactyl-power/config.yml`
2. Check file permissions (should be readable)
3. Verify it's a `.yml` file, not `.yaml` or `.txt`
4. Check Velocity console for error messages

### "Values are using defaults"

**Cause**: Configuration keys are incorrect

**Solution**:
1. Compare with `config.yml.example`
2. Check key names are spelled correctly
3. Verify indentation is correct
4. Use online YAML validator

## Migration from JSON to YAML

If you were using the old JSON format:

1. The new YAML config will be created automatically
2. Edit the new `config.yml` with your settings
3. Delete the old `pyrodactyl-power.json` file (optional)
4. Restart Velocity

The plugin will not automatically migrate settings from JSON to YAML, so you'll need to manually enter them in the new `config.yml` file.

## Online YAML Validator

Test your YAML syntax here: https://www.yamllint.com/

## Need Help?

1. Check the `config.yml.example` file for reference
2. Review this guide for each configuration option
3. Check the main README.md for general documentation
4. Verify your Pyrodactyl credentials are correct

---

**Version**: 1.0-SNAPSHOT  
**Format**: YAML 1.1  
**Last Updated**: May 2, 2026
