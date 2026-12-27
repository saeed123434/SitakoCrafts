# SitakoCrafts

> Custom timed crafting, category browser, and in-game recipe editor for Paper 1.20.1.

**Version:** `1.0.0` · **Platform:** `Paper 1.20+` · **Java:** `17+` · **Source Files:** `25 main / 1 test`

---

## How It Works

Replaces static crafting tables with a categorized GUI crafting workstation (`/crafts`) supporting custom items, timed crafting queues, and visual progress tracking. Admins can create, edit, and organize recipes directly in-game via `/admincraft` without hand-editing raw NBT.

## Key Features

- Categorized custom crafting GUI with timed crafting jobs and claim queue.
- In-game `/admincraft` visual recipe builder supporting custom items and metadata.
- Configurable categories, permissions, and craft cooldowns.

## Commands

| Command | Usage | Description |
| :--- | :--- | :--- |
| `/crafts` | `/craft [queue]` | Open the SitakoCrafts custom crafting category menu. |
| `/admincraft` | `/admincraft [reload|help|open]` | Manage SitakoCrafts categories and custom recipes. |

## Permissions

| Permission Node | Default | Description |
| :--- | :---: | :--- |
| `sitakocrafts.use` | `true` | Allows players to open the custom crafting menu and craft items. |
| `sitakocrafts.admin` | `op` | Allows full administration of custom categories and recipes. |

## Configuration & Integrations

- `config.yml` sections: `prefix`, `settings`, `messages`

## Build & Installation

```bash
mvn clean package
```

1. Copy the compiled JAR from `target/` into your server's `plugins/` folder.
2. Restart the server to generate default configuration files.

---

*Part of the **TakoMC / Sitako** custom Minecraft plugin suite.*
