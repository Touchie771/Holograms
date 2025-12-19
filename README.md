# Holograms

A simple Paper plugin that lets you create persistent holograms using modern display entities:

- `TextDisplay` holograms (with MiniMessage formatting)
- `BlockDisplay` / `ItemDisplay` material holograms (any `Material`)

Holograms are persisted to `plugins/Holograms/holograms.yml` and will be restored automatically on server start.

## Requirements

- Paper `1.21.x`
- Java `21`

## Building

```bash
./gradlew build
```

The plugin jar will be in:

- `build/libs/`

## Installing

- Build the jar (or download a release jar if you have one)
- Drop it into your server’s `plugins/` folder
- Start/restart the server

## Commands

Base command:

- `/holograms`

### Create

- `/holograms create text <text...>`
  - Creates a text hologram at your location.
  - `<text...>` supports MiniMessage.

- `/holograms create block <material>`
  - Creates a material hologram at your location.
  - Works with **any** `Material`:
    - If it’s a block material, it spawns a `BlockDisplay`.
    - Otherwise it spawns an `ItemDisplay`.

### Delete

- `/holograms delete <id>`

### List

- `/holograms list`

### Edit

- `/holograms edit <id> <value...>`
  - If the hologram is `TEXT`, `<value...>` is the new text (MiniMessage supported).
  - If the hologram is a material hologram (`BLOCK`/`ITEM`), `<value...>` is a `Material` name.
    - You can switch between block and item holograms by changing the material.

### Move

- `/holograms move <id>`
  - Moves the hologram to your current location.

### Teleport

- `/holograms tp <id>`
  - Teleports you to the hologram.

## Permissions

- `holograms.main`
- `holograms.create`
- `holograms.delete`
- `holograms.list`
- `holograms.edit`
- `holograms.move`
- `holograms.tp`

## MiniMessage examples

- `/holograms create text <gold><bold>Hello</bold></gold>`
- `/holograms edit 1 <green>Updated text</green>`

## Data format

Holograms are stored in `plugins/Holograms/holograms.yml`.

- Each hologram entry stores:
  - `type`: `TEXT`, `BLOCK`, or `ITEM`
  - `world`, `x`, `y`, `z`, `yaw`, `pitch`
  - `text` (for `TEXT`) or `material` (for `BLOCK`/`ITEM`)