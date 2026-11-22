---
description: ChatUtil, TimeUtil, MessageUtil and ProgressBarBuilder.
icon: message
---

# Chat utilities

## ChatUtil

Sends and converts MiniMessage text.

```java
ChatUtil.send(player, "<green>You joined the queue.");
ChatUtil.send(Bukkit.getConsoleSender(), "<yellow>Server ready.");
```

| Method | What it does |
| --- | --- |
| `send(sender, text)` | Send MiniMessage text to a player or the console |
| `send(sender, component)` | Send an Adventure component |
| `translate(text)` | MiniMessage text → `Component` |
| `legacy(text)` | MiniMessage text → a legacy `§` string, for old APIs |
| `plain(text)` / `plain(component)` | Strip all formatting |
| `escape(text)` | Escape tags so text from players shows as typed |
| `gradient(text, from, to)` | A gradient between two `java.awt.Color`s |
| `rainbow(text)` | Rainbow text |

{% hint style="warning" %}
Always `escape` text that players typed, like chat messages or names they chose. Otherwise they
can use tags like `<click>` or `<obf>` in it.
{% endhint %}

```java
ChatUtil.send(player, "<gray>Your nickname is now <white>" + ChatUtil.escape(nickname));
```

## TimeUtil

Formats and parses durations in milliseconds.

| Method | Example output |
| --- | --- |
| `formatIntoMMSS(ms)` | `04:05` |
| `formatIntoHHMMSS(ms)` | `01:04:05` |
| `formatIntoFancy(ms)` | `3.2s` under a minute, `04:05` above |
| `formatIntoDetailedString(ms)` | `4 minutes 5 seconds` |
| `formatIntoShortString(ms)` | `4m` |
| `parseTime("1h30m")` | `5400000` |

`parseTime` understands `y`, `M` (months), `w`, `d`, `h`, `m` and `s`, and returns `0` for `perm`.

## MessageUtil

| Method | What it does |
| --- | --- |
| `sendCenteredMessage(player, text)` | Send a message centered in the chat box |
| `center(text)` | Center a message without sending it |

```java
MessageUtil.sendCenteredMessage(player, "<gold><b>VICTORY!");
MessageUtil.sendCenteredMessage(player, "<gray>You won with <white>12</white> kills.");
```

## ProgressBarBuilder

Makes a text progress bar like `||||||||||||||||||||`, with the filled part in one color and the rest in another.

```java
ProgressBarBuilder bar = new ProgressBarBuilder(20, '|', "<green>", "<gray>"); // 20 characters, green filled, gray empty

double percent = bar.percentage(xp, xpNeeded);    // 0 to 100
String text = bar.build(percent / 100.0 * 20);     // pass how many characters to fill

ChatUtil.send(player, "<yellow>Level progress: " + text + " <white>" + (int) percent + "%");
```

{% hint style="warning" %}
`build` takes the number of characters to fill, not a percentage. Passing a percentage larger
than the bar's length throws an error, so convert it as shown above.
{% endhint %}

| Constructor argument | Default | What it is |
| --- | --- | --- |
| `steps` | `10` | How many characters long |
| `character` | `⬛` | The character to repeat |
| `completedColor` | `§a` (green) | The color code of the filled part |
| `uncompletedColor` | `§c` (red) | The color code of the empty part |

The default colors are legacy `§` codes. When you send the bar with `ChatUtil`, pass MiniMessage
tags like `"<green>"` instead, as in the example.

`colorPercentage(percent)` returns red below 30%, yellow below 100% and green at 100%.
