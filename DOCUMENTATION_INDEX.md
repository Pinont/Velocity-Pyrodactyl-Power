# PyrodactylPower Documentation Index

## 📖 Documentation Structure

### Quick Start (Start Here!)

**For impatient users:** Read [QUICKSTART.md](QUICKSTART.md)
- 5-minute setup guide
- Step-by-step instructions
- Common issues and solutions

---

### Main Documentation

**For complete information:** Read [README.md](README.md)
- Features overview
- Installation instructions
- Full usage guide
- Troubleshooting section
- Security considerations

---

### Configuration

**For setup questions:** Read [CONFIGURATION.md](CONFIGURATION.md)
- Detailed field descriptions
- How to get API credentials
- Configuration examples
- Network and security notes
- Configuration troubleshooting

---

### Usage Examples

**For practical scenarios:** Read [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md)
- Command examples
- Real-world scenarios
- Permission setup examples
- Script examples
- Best practices

---

### Build Information

**For developers:** Read [BUILD_SUMMARY.md](BUILD_SUMMARY.md)
- Project structure
- Features implemented
- Build instructions
- Dependencies list
- Code statistics

---

## 🚀 Getting Started Roadmap

### Path 1: I Just Want to Use It (5 minutes)
1. Read: [QUICKSTART.md](QUICKSTART.md)
2. Download: `target/pyrodactyl-power-1.0-SNAPSHOT.jar`
3. Install and configure
4. Start using!

### Path 2: I Want to Understand Everything (30 minutes)
1. Read: [README.md](README.md) - Main documentation
2. Read: [CONFIGURATION.md](CONFIGURATION.md) - Setup details
3. Read: [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) - How to use
4. Check: [BUILD_SUMMARY.md](BUILD_SUMMARY.md) - Technical details

### Path 3: I'm a Developer (varies)
1. Read: [BUILD_SUMMARY.md](BUILD_SUMMARY.md) - System overview
2. Review: Source code in `src/main/java/`
3. Read: [CONFIGURATION.md](CONFIGURATION.md) - Configuration system
4. Build: `mvn clean package`

---

## 📋 Quick Reference

### Installation
- **Where to put the JAR:** `plugins/` folder in your Velocity directory
- **How to start:** Restart Velocity after placing the JAR
- **Configuration file:** Created at `plugins/pyrodactyl-power/pyrodactyl-power.json` on first run

### Commands
```
/pyropower start <server_id>
/pyropower stop <server_id>
/pyropower restart <server_id>
/pyropower kill <server_id>
```

### Permission
```
pyropower.admin
```

### Configuration
```json
{
  "api_url": "https://your-panel.com",
  "api_key": "your-api-key"
}
```

---

## 🆘 Finding Answers

### "How do I install this?"
→ [QUICKSTART.md](QUICKSTART.md) or [README.md](README.md) - Installation section

### "How do I configure it?"
→ [CONFIGURATION.md](CONFIGURATION.md) or [QUICKSTART.md](QUICKSTART.md) - Configure section

### "What commands can I use?"
→ [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) or [README.md](README.md) - Usage section

### "How do I get an API key?"
→ [CONFIGURATION.md](CONFIGURATION.md) - How to Generate section

### "How do I set permissions?"
→ [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) - Permission Examples section

### "It's not working!"
→ [README.md](README.md) - Troubleshooting section

### "I have a network error"
→ [CONFIGURATION.md](CONFIGURATION.md) - Network Considerations section

### "What does this error mean?"
→ [README.md](README.md) - Troubleshooting section

### "Can I use multiple panels?"
→ [CONFIGURATION.md](CONFIGURATION.md) - Advanced Configuration Tips section

### "I want to rebuild from source"
→ [BUILD_SUMMARY.md](BUILD_SUMMARY.md) - Build Instructions section

---

## 📁 File Reference

| File | Purpose | Read Time |
|------|---------|-----------|
| `QUICKSTART.md` | Fast setup guide | 5 min |
| `README.md` | Complete documentation | 15 min |
| `CONFIGURATION.md` | Detailed config reference | 10 min |
| `USAGE_EXAMPLES.md` | Practical examples | 10 min |
| `BUILD_SUMMARY.md` | Build & technical info | 5 min |
| `pyrodactyl-power.example.json` | Config example | 1 min |
| `pom.xml` | Maven build config | - |
| `velocity-plugin.json` | Plugin metadata | - |

---

## 🔍 Documentation Topics

### Installation & Setup
- [QUICKSTART.md](QUICKSTART.md) - Step by step
- [README.md](README.md) - Installation section
- [CONFIGURATION.md](CONFIGURATION.md) - Configuration steps

### Configuration
- [CONFIGURATION.md](CONFIGURATION.md) - Full reference
- [QUICKSTART.md](QUICKSTART.md) - Section on configuration
- `pyrodactyl-power.example.json` - Example file

### Using the Plugin
- [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) - Command examples
- [README.md](README.md) - Usage section
- [QUICKSTART.md](QUICKSTART.md) - Usage section

### Permissions
- [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) - Permission examples
- [README.md](README.md) - Permissions section

### API Integration
- [CONFIGURATION.md](CONFIGURATION.md) - Getting API credentials
- [README.md](README.md) - API Integration section

### Troubleshooting
- [README.md](README.md) - Troubleshooting section
- [QUICKSTART.md](QUICKSTART.md) - Common Issues section
- [CONFIGURATION.md](CONFIGURATION.md) - Configuration troubleshooting

### Security
- [CONFIGURATION.md](CONFIGURATION.md) - Security notes
- [README.md](README.md) - Security Considerations section

### Advanced Topics
- [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) - Advanced patterns
- [CONFIGURATION.md](CONFIGURATION.md) - Advanced configuration
- [BUILD_SUMMARY.md](BUILD_SUMMARY.md) - Developer info

### Building from Source
- [BUILD_SUMMARY.md](BUILD_SUMMARY.md) - Build instructions
- `pom.xml` - Maven configuration

---

## 💡 Tips for Different Users

### Server Admins
1. Start with [QUICKSTART.md](QUICKSTART.md)
2. Then read [CONFIGURATION.md](CONFIGURATION.md)
3. Use [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) as reference
4. Bookmark [README.md](README.md) for troubleshooting

### Network Operators
1. Read [README.md](README.md) completely
2. Study [CONFIGURATION.md](CONFIGURATION.md) for security
3. Plan deployment using [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md)
4. Reference [BUILD_SUMMARY.md](BUILD_SUMMARY.md) for integration

### Developers
1. Start with [BUILD_SUMMARY.md](BUILD_SUMMARY.md)
2. Review source code in `src/main/java/`
3. Check `pom.xml` for dependencies
4. Read [CONFIGURATION.md](CONFIGURATION.md) for details

### Permission Admins
1. Read [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md) - Permission examples
2. Reference [README.md](README.md) - Permissions section
3. Implement using your permission plugin's syntax

---

## 📚 Additional Resources

### Velocity Documentation
- Official Docs: https://docs.velocitypowered.com/
- GitHub: https://github.com/PaperMC/Velocity

### Pyrodactyl Documentation
- Check your Pyrodactyl instance for API docs
- Usually at: `https://your-panel.com/api/`

### Java & Maven
- Maven: https://maven.apache.org/
- Java 21: https://www.oracle.com/java/

### Permission Plugins
- LuckPerms: https://luckperms.net/
- PermissionsEx: https://pex.djventus.com/
- Essentials: https://essentials.xyzeric.com/

---

## 🎯 Common Workflows

### Workflow 1: First-Time Setup
```
1. Read QUICKSTART.md (5 min)
2. Download JAR (1 min)
3. Install JAR (1 min)
4. Restart Velocity (1 min)
5. Edit config (2 min)
6. Set permissions (2 min)
7. Test command (2 min)
Total: ~15 minutes
```

### Workflow 2: Troubleshooting an Issue
```
1. Check Velocity console logs
2. Find issue type (setup? config? command?)
3. Refer to appropriate doc section:
   - Setup issues → README.md Troubleshooting
   - Config issues → CONFIGURATION.md Troubleshooting
   - Command issues → USAGE_EXAMPLES.md Troubleshooting
4. Implement solution
5. Test again
```

### Workflow 3: Deploying to Your Network
```
1. Read README.md completely (~15 min)
2. Read CONFIGURATION.md completely (~10 min)
3. Read BUILD_SUMMARY.md (~5 min)
4. Plan deployment
5. Install on test proxy
6. Test all commands
7. Set up permissions
8. Deploy to production
9. Monitor console logs
```

---

## ✅ Documentation Checklist

Before using the plugin, you should have read:
- [ ] QUICKSTART.md (or README.md Installation section)
- [ ] CONFIGURATION.md (for your specific setup)
- [ ] Appropriate section of USAGE_EXAMPLES.md

Before deploying to production, you should have:
- [ ] Read README.md completely
- [ ] Tested on a test proxy
- [ ] Reviewed CONFIGURATION.md security section
- [ ] Set up proper permissions
- [ ] Have a rollback plan

---

## 🆘 Still Need Help?

If you can't find what you need:

1. **Check the index above** - Find your topic
2. **Search the docs** - Use your browser's find (Ctrl+F or Cmd+F)
3. **Check the troubleshooting sections**
4. **Review README.md** - Most issues covered there
5. **Check Velocity console logs** - Often contains helpful error messages

---

## 📝 Document Version

- **Created:** May 2, 2026
- **Documentation Set:** Complete
- **Plugin Version:** 1.0-SNAPSHOT

All documentation files are included with your download. Keep them together for reference!

---

**Ready to get started? [Start with QUICKSTART.md →](QUICKSTART.md)**
