---
description: A core library plugin for Paper that handles the boilerplate network plugins need.
icon: house
---

# Introduction

Kiban (基盤, "foundation") is a core library plugin for [Paper](https://papermc.io). It handles the
boilerplate most network plugins need, so your own plugins can stay focused on gameplay.

You install Kiban once on the server, and every plugin you write can use its modules: menus,
commands, scoreboards, NPCs and more. All text supports
[MiniMessage](https://docs.advntr.dev/minimessage/format.html), so `<gold><b>Hello` works everywhere.

## What's included

<table data-view="cards">
<thead><tr><th></th><th></th><th data-hidden data-card-target data-type="content-ref"></th></tr></thead>
<tbody>
<tr><td><strong>Menus</strong></td><td>Chest menus, paginated menus, framed box menus and native dialog screens, with a set of ready-made buttons.</td><td><a href="modules/menus/README.md">Menus</a></td></tr>
<tr><td><strong>Commands</strong></td><td>Annotation-based commands with sub-commands, flags, tab completion and custom argument types.</td><td><a href="modules/commands.md">Commands</a></td></tr>
<tr><td><strong>Entities</strong></td><td>Mannequin NPCs and TextDisplay/ItemDisplay holograms, with skins, equipment, clickable lines and particle animations.</td><td><a href="modules/entities/README.md">Entities</a></td></tr>
<tr><td><strong>Scoreboard</strong></td><td>Flicker-free sidebars with animated titles.</td><td><a href="modules/scoreboard.md">Scoreboard</a></td></tr>
<tr><td><strong>Tablist</strong></td><td>A full 4 × 20 custom tablist with skins, ping bars, header and footer.</td><td><a href="modules/tablist.md">Tablist</a></td></tr>
<tr><td><strong>Timers</strong></td><td>Per-player cooldowns and timers, shown on Lunar Client's cooldown HUD.</td><td><a href="modules/timers/README.md">Timers</a></td></tr>
</tbody>
</table>

The full list of modules:

| Module | What it does |
| --- | --- |
| [Boss bars](modules/boss-bars.md) | Global and per-player boss bars, including timed and countdown bars |
| [Commands](modules/commands.md) | Annotation-based commands with sub-commands, flags and custom parameter types |
| [Entities](modules/entities/README.md) | [NPCs](modules/entities/npcs.md) (Mannequins) and [holograms](modules/entities/holograms.md) (TextDisplay and ItemDisplay) |
| [Items](modules/items/README.md) | Clickable hotbar [items](modules/items/item.md) and [item layouts](modules/items/item-layout.md) |
| [Menus](modules/menus/README.md) | Normal, paginated, box, hopper and confirm menus, plus native [dialogs](modules/menus/dialogs.md) |
| [Nametags](modules/nametags.md) | Per-viewer prefixes and suffixes, with Lunar Client (Apollo) support |
| [Scoreboard](modules/scoreboard.md) | Sidebar scoreboard with animated titles |
| [Tablist](modules/tablist.md) | Custom tablist |
| [Timers](modules/timers/README.md) | [Player timers](modules/timers/player-timers.md) and server-wide [custom timers](modules/timers/custom-timers.md) |
| [Visibility](modules/visibility.md) | Decide which players can see each other |
| [Chat prompts](utilities/prompts.md) | Ask a player to type a value in chat |
| [Utilities](utilities/item-builder.md) | `ItemBuilder`, `ChatUtil`, `TimeUtil` and more |

## Supported versions

| Minecraft | Supported |
| --- | --- |
| 1.21.11 | ✅ |
| 26.1 | ✅ |
| 26.2 | ✅ |

{% hint style="warning" %}
Kiban runs on **Paper** only. Spigot is not supported.
{% endhint %}

## Where to start

1. [Install Kiban](getting-started/installation.md) on your server and add it to your plugin.
2. Read [Core concepts](getting-started/core-concepts.md) to learn how modules and adapters work.
3. Pick a module from the sidebar. Every page has copy-paste examples.
