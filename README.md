# Kiban

Kiban (基盤, "foundation") is a core library plugin for Paper. It handles the
boilerplate most network plugins need, so your own plugins can stay focused on gameplay.

## Features

- Boss bars, including timed and countdown bars
- Annotation-based commands with sub-commands, flags and custom parameter types
- NPCs and holograms
- Hotbar items and item layouts
- Menus: normal, paginated, box and native dialogs
- Nametags, with Lunar Client (Apollo) support
- Scoreboard
- Tablist
- Player timers and cooldowns
- Player visibility
- [MiniMessage](https://docs.advntr.dev/minimessage/format.html) support

## Supported versions

- 1.21.11
- 26.1
- 26.2

Paper only. Spigot is not supported.

## Documentation

Setup guides and examples for every module are in the [documentation](https://docs.saki.gg/).

## Quick start

Maven
```xml
<repositories>
    <repository>
        <id>saki-releases</id>
        <url>https://repo.saki.gg/releases</url>
    </repository>
</repositories>
```

```xml
<dependency>
    <groupId>gg.saki.kiban</groupId>
    <artifactId>core</artifactId>
    <version>1.0-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```
Gradle Kotlin
```kotlin
repositories {
    maven {
        name = "sakiReleases"
        url = uri("https://repo.saki.gg/releases")
    }
}

dependencies {
    compileOnly("gg.saki.kiban:core:1.0-SNAPSHOT")
}
```
Gradle Groovy
```groovy
repositories {
    maven {
        name "sakiReleases"
        url "https://repo.saki.gg/releases"
    }
}

dependencies {
    compileOnly 'gg.saki.kiban:core:1.0-SNAPSHOT'
}
```

Add `depend: [Kiban]` to your `plugin.yml`. See [Installation](docs/getting-started/installation.md) for building from source.

## License

Kiban is released under the [MIT License](LICENSE).
