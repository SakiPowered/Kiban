# Installation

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

The plugin is built to `dist/target/Kiban.jar`. Put it in your server's `plugins` folder.

## Dependency

```xml
<dependency>
    <groupId>gg.saki.kiban</groupId>
    <artifactId>core</artifactId>
    <version>1.0-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```

```yaml
depend: [Kiban]
```

{% hint style="warning" %}
Kiban is already on the server at runtime, so don't shade it into your jar.
{% endhint %}

## Getting a module

Every feature lives in a module. Grab one from the Kiban instance:

```java
BossBarModule bossBars = Kiban.getInstance().getModule(BossBarModule.class);
```
