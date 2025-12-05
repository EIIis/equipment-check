# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a RuneLite plugin project using Gradle as the build system. RuneLite is a popular third-party client for Old School RuneScape. The plugin system uses:
- **Dependency Injection**: Google Guice for component wiring
- **Event-driven architecture**: Subscribe to RuneLite events using `@Subscribe` annotations
- **Configuration system**: Interface-based configs using `@ConfigGroup` and `@ConfigItem`

## Build Commands

```bash
# Build the plugin
./gradlew build

# Build a fat JAR for testing (includes all dependencies)
./gradlew shadowJar

# Clean build artifacts
./gradlew clean

# Run tests
./gradlew test
```

The shadowJar task creates a standalone JAR at `build/libs/equipment-check-1.0-SNAPSHOT-all.jar` that can be loaded in RuneLite for testing.

## Development Workflow

**Testing the plugin in RuneLite:**
1. Build the shadow JAR: `./gradlew shadowJar`
2. Run the test harness: `java -jar build/libs/equipment-check-1.0-SNAPSHOT-all.jar`
   - This launches RuneLite with the plugin pre-loaded via `ExternalPluginManager.loadBuiltin()`

**Plugin entry points:**
- `ExamplePlugin.java` - Main plugin class extending `Plugin`
- `startUp()` - Called when plugin is enabled
- `shutDown()` - Called when plugin is disabled
- `@Subscribe` methods - Event handlers for RuneLite events

## Architecture

**Plugin lifecycle:**
- Plugins extend `net.runelite.client.plugins.Plugin`
- Use `@PluginDescriptor` to define metadata (name, description, tags)
- Inject dependencies with `@Inject` (Client, Config, etc.)
- Subscribe to events with `@Subscribe` on methods

**Configuration:**
- Create a config interface extending `net.runelite.client.config.Config`
- Use `@ConfigGroup` to namespace settings
- Use `@ConfigItem` for individual settings with UI metadata
- Provide the config via `@Provides` method in the plugin class

**Client interaction:**
- Inject `Client` to access game state and manipulate the client
- Use `Client.addChatMessage()` to send messages to the game chat
- Access game state via `Client.getGameState()` or event handlers

## Project Structure

```
src/main/java/com/example/
  ExamplePlugin.java       - Main plugin class with event handlers
  ExampleConfig.java       - Configuration interface

src/test/java/com/example/
  ExamplePluginTest.java   - Test harness main class for local testing
```

## Dependencies

- RuneLite client API (latest.release from repo.runelite.net)
- Lombok for boilerplate reduction (@Slf4j, etc.)
- JUnit 4 for testing
- Java 11 target (configured in build.gradle)

## Plugin Metadata

Update `runelite-plugin.properties` when changing:
- Plugin display name
- Author information
- Description
- Main plugin class path
