# PyrodactylPower - Quick Start Guide

## 5-Minute Setup

### Step 1: Install the Plugin
1. Download `pyrodactyl-power-1.0-SNAPSHOT.jar`
2. Place it in your Velocity `plugins/` directory
3. Restart Velocity

### Step 2: Get Your API Credentials
1. Log in to your Pyrodactyl panel
2. Click **Account Settings** → **API Tokens**
3. Click **Create Token**
4. Set permissions:
   - ✓ `server:power:start`
   - ✓ `server:power:stop`
   - ✓ `server:power:restart`
   - ✓ `server:power:kill`
5. Click **Create** and copy the token

### Step 3: Configure the Plugin
1. Find `plugins/pyrodactyl-power/pyrodactyl-power.json`
2. Edit it with a text editor:
```json
{
  "api_url": "https://your-panel-url.com",
  "api_key": "paste-your-api-token-here"
}
```
3. Save the file
4. Restart Velocity or run `/reload` if you have the command

### Step 4: Set Permissions
Give yourself or your admins permission:
```
/lp user <username> permission set pyropower.admin true
```

### Step 5: Use the Command
Get your server ID from the Pyrodactyl URL and use it:
```
/pyropower start 12345678
/pyropower stop 12345678
/pyropower restart 12345678
/pyropower kill 12345678
```

## Common Issues

### "Please edit the configuration file" message
- Go to `plugins/pyrodactyl-power/pyrodactyl-power.json`
- Replace placeholder values with your actual credentials
- Restart Velocity

### "You don't have permission" message
- Ask your admin to give you the `pyropower.admin` permission
- Or run: `/lp user <username> permission set pyropower.admin true`

### "Failed to send power command" message
- Check your API key is correct
- Check your Pyrodactyl URL is correct
- Check the server ID is correct
- Check your network connection

## Need Help?

- Check the full README.md for detailed documentation
- Verify your API credentials in the Pyrodactyl panel
- Check Velocity console logs for error messages
