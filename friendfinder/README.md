# Friend Finder (Fabric, Minecraft 1.21.11)

Client-side only. Draws a line from your crosshair to each player whose username is on
your friend list. Works on any server. It shows only players your client already has
loaded (within server render distance) and sends nothing to the server.

## Build
1. Install JDK 21.
2. Open https://fabricmc.net/develop, pick 1.21.11, and copy the current Fabric API, loader
   and Loom versions into `gradle.properties` (replace CHECK_FABRICMC_NET_DEVELOP).
3. Run `./gradlew build` (no wrapper? run `gradle wrapper` first).
4. Jar: `build/libs/friendfinder-1.0.0.jar` (not the -sources jar).

## Install
Put the jar and Fabric API in `.minecraft/mods` with Fabric Loader for 1.21.11.

## Use
Launch once to create `config/friendfinder.json`, then edit `friends` with your friends'
usernames. Press H in game to reload the list, G to toggle the lines.
Config: `colorHex` (default #00FF66), `lineWidth`, `maxDistance` (0 = unlimited).

## Troubleshooting
- Compile errors on `WorldRenderEvents`, `ctx.matrices()`, `setLineWidth`, `KeyMapping.Category`,
  `Identifier`, or `getGameProfile().name()`: these changed around 1.21.9-1.21.11; adjust to the current API.
- No line: friend must be online, loaded near you, and spelled correctly in the list.
- Lines hidden behind blocks: vanilla line rendering depth-tests.
