---
description: Put Kiban on your server and add it to your plugin.
icon: download
---

# Installation

## Requirements

| Requirement | Notes |
| --- | --- |
| [Paper](https://papermc.io/downloads) 1.21.11, 26.1 or 26.2 | Spigot is not supported |
| Java 21 | |
| [PacketEvents](https://modrinth.com/plugin/packetevents) | **Required.** Kiban won't load without it |
| [Apollo](https://lunarclient.dev/apollo/introduction) | Optional. Adds Lunar Client nametags and cooldowns |
| WorldEdit | Optional |

## Server setup

{% stepper %}
{% step %}
### Install PacketEvents

Download PacketEvents and put it in your server's `plugins` folder.
{% endstep %}

{% step %}
### Install Kiban

Put `Kiban.jar` in the same `plugins` folder. See [Building it yourself](#building-it-yourself) to make the jar.
{% endstep %}

{% step %}
### Start the server

The console logs which version module Kiban picked, for example:

```
[Kiban] Kiban using gg.saki.kiban.v26_1 for Minecraft 26.1.
```

If the console says that no `KibanAI` supports your version, you're on a Minecraft version Kiban doesn't support, and the server shuts down.
{% endstep %}
{% endstepper %}

## Building it yourself

You need Java 21, Maven and [BuildTools](https://www.spigotmc.org/wiki/buildtools/). Each version
module compiles against its own server jar, so run BuildTools once for each version first.

```bash
git clone https://github.com/SakiPowered/Kiban.git
cd Kiban
java -jar BuildTools.jar --rev 1.21.11 --remapped
java -jar BuildTools.jar --rev 26.1
java -jar BuildTools.jar --rev 26.2
mvn clean install
```

The plugin is built to `dist/target/Kiban.jar`. `mvn install` also puts Kiban in your local Maven
repository, so your own plugins can depend on it.

## Adding Kiban to your plugin

{% tabs %}
{% tab title="Maven" %}
```xml
<dependency>
    <groupId>gg.saki.kiban</groupId>
    <artifactId>core</artifactId>
    <version>1.0-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```
{% endtab %}

{% tab title="Gradle (Kotlin)" %}
```kotlin
repositories {
    mavenLocal()
}

dependencies {
    compileOnly("gg.saki.kiban:core:1.0-SNAPSHOT")
}
```
{% endtab %}

{% tab title="Gradle (Groovy)" %}
```groovy
repositories {
    mavenLocal()
}

dependencies {
    compileOnly 'gg.saki.kiban:core:1.0-SNAPSHOT'
}
```
{% endtab %}
{% endtabs %}

Then tell the server your plugin needs Kiban, so Kiban loads first:

{% tabs %}
{% tab title="plugin.yml" %}
```yaml
depend: [Kiban]
```
{% endtab %}

{% tab title="paper-plugin.yml" %}
```yaml
dependencies:
  server:
    Kiban:
      load: BEFORE
      required: true
```
{% endtab %}
{% endtabs %}

{% hint style="warning" %}
Kiban is already on the server at runtime, so don't shade it into your jar. Use `provided`
(Maven) or `compileOnly` (Gradle).
{% endhint %}

## Your first module call

Every feature lives in a module. Get one from the Kiban instance in your plugin's `onEnable`:

```java
public class ExamplePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        ScoreboardModule scoreboard = Kiban.getInstance().getModule(ScoreboardModule.class);

        scoreboard.setAdapter(builder -> {
            builder.setTitle("<gold><b>EXAMPLE");
            builder.addLine("<yellow>Hello from Kiban!");
        });
    }
}
```

Join the server and you'll see the scoreboard. Next, read [Core concepts](core-concepts.md).
