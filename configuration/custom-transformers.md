# Custom transformers

[Configuration](README.md) · [Install a JAR](#install-a-jar) · [Try the example](#try-the-example) · [Java API](#java-api) · [Troubleshooting](#troubleshooting)

A custom transformer is a Java add-on that changes classes in your project. You can give it a
settings panel, save its options with the project and use the same configuration from the CLI.

> **Build requirement**
>
> Use matching qProtect 2.0.0 core and GUI builds with local add-on support. The example
> uses the 2.0.0 API from [qTechnologies Nexus](https://nexus.qtechnologies.dev/#browse/welcome).

## Install a JAR

1. Close qProtect. Create the `custom` folder in your [application data directory](command-line.md#application-data) if needed.
2. Copy the add-on JAR directly into that folder. Keep only one version of each add-on.
3. Restart qProtect. Under **Transformers**, look for the add-on by name.
   Enable it, choose its settings and use **Project → Save project**.

| Environment | Add-on folder |
| --- | --- |
| Windows | `%APPDATA%\qProtect\custom` |
| macOS | `~/Library/Application Support/qProtect/custom` |
| Linux | `~/qProtect/custom` |
| CLI with `-l` or `--use-local-dir` | `./qProtect/custom` relative to the working directory |

**Only install JARs you trust.** The desktop runs registration code when it discovers add-ons,
even if you leave the transformer disabled. To uninstall one, close qProtect, remove its JAR
and restart.

For remote jobs with custom settings, qProtect runs the add-on locally before sending the
modified input to the worker. The JAR and `customConfiguration` stay on your machine.
Anything the add-on writes into classes or resources travels with the input. On a fully local
run, custom transformers run after the built-in transformers, before final packaging.

## Try the example

[Base64 Strings](https://github.com/qTechnologiesV2/qprotect-docs/tree/main/examples/base64-strings)
replaces string loads in Java methods with Base64 text and inserts a decoder at each use.
The program prints the same text. **Base64 is reversible encoding.** Use this example to
learn the API. For string encryption, see [Transformer Settings](transformers.md#string-encryption).

### Build the add-on

Use **JDK 21** and **Maven**. [Download the docs ZIP](https://github.com/qTechnologiesV2/qprotect-docs/archive/refs/heads/main.zip)
or clone the docs repository. Open a terminal in `examples/base64-strings` and run the
following commands from that folder.

```shell
mvn package
jar tf target/base64-strings-1.0.0.jar
```

The [example POM](../examples/base64-strings/pom.xml) points Maven to qTechnologies Nexus
for `dev.mdma.qprotect:qprotect-api:2.0.0`. You only need the API to compile the add-on.
The core JAR is needed when you run qProtect.

[Install](#install-a-jar) `target/base64-strings-1.0.0.jar` and restart qProtect.
The panel is called **Base64 Strings**.

### Run the demo

Build [SampleApp.java](../examples/base64-strings/demo/SampleApp.java) and run it once to see
the original output.

```shell
javac --release 21 -encoding UTF-8 -d demo/classes demo/SampleApp.java
jar --create --file demo/input.jar --main-class SampleApp -C demo/classes .
java -jar demo/input.jar
```

The included [demo/defaults.json](../examples/base64-strings/demo/defaults.json) turns on the
add-on and leaves one method untouched. The dot in `"example.base64"` is part of a single key.

```json
{
  "schemaVersion": 1,
  "targets": [{"input": "demo/input.jar", "output": "demo/output.jar"}],
  "runtime": {"java": 21, "android": 0},
  "customConfiguration": {
    "example.base64": {
      "enabled": true,
      "minimumLength": 1,
      "exclusions": ["SampleApp#plain()Ljava/lang/String;"],
      "inclusions": []
    }
  }
}
```

**Desktop** — Choose **Project → Import project…**, open `demo/defaults.json` and check the
input and output paths. If you started the GUI elsewhere, select `demo/input.jar` and
`demo/output.jar` using the file pickers. Open **Transformers → Base64 Strings**,
check **Minimum length** and the exclusion for `plain()`, then select **Run**.

**Command line** — Use the normal [CLI sign-in](command-line.md) and run the same project.
Replace `/path/to` with the directory containing your qProtect core JAR.

```shell
java -jar "/path/to/qprotect-core-2.0.0.jar" -c demo/defaults.json
```

### Verify the result

```shell
java -Xverify:all -jar demo/output.jar
javap -c -classpath demo/output.jar SampleApp
```

The output should match the original program. In the disassembly, `greeting()` loads
`SGVsbG8gZnJvbSBxUHJvdGVjdCE=` and calls `Base64.getDecoder()`. The excluded `plain()`
still loads `This line stays plain.` directly.

| Try this in the desktop | Expected result |
| --- | --- |
| Run the imported project as supplied | Four literals change, including both branches of `status()`. |
| Set **Minimum length** to `15`, save the project and reopen it | The value stays at `15`. Only `greeting()` and `international()` change. |
| Exclude `SampleApp` globally, then include `SampleApp#greeting()Ljava/lang/String;` in the add-on | Only `greeting()` changes. |
| Turn off **Base64 Strings** | The add-on leaves every literal alone. |

## Java API

To write your own transformer, start with the example's two Java files and one service file.
Use your own package and stable IDs. In an existing Maven project, merge these entries
into the `<repositories>` and `<dependencies>` sections of your `pom.xml`.

```xml
<repositories>
    <repository>
        <id>qtechnologies-public</id>
        <url>https://nexus.qtechnologies.dev/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>dev.mdma.qprotect</groupId>
        <artifactId>qprotect-api</artifactId>
        <version>2.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

The `provided` scope makes the API available at compile time. qProtect supplies it at runtime.
Keep qProtect and its bundled libraries out of the add-on JAR. Your provider's `apiVersion`
must match the host's major API version and cannot be newer than the host. An older API
within the same major version can load with a warning.

### Register the add-on

[Base64Addon.java](../examples/base64-strings/src/main/java/dev/qtechnologies/example/Base64Addon.java)
is the entry point. Give the public provider a public no-argument constructor, either implicit
or explicit.

```java
@QProtectExtension(id = "example.base64", name = "Base64 Strings", apiVersion = "2.0.0")
public final class Base64Addon extends QProtectAddon {
  @Override
  public void register(ExtensionRegistry registry) {
    registry.transformer(Base64Strings.class, Base64Strings::new);
  }
}
```

Create the following plain text file under `src/main/resources`. Its filename is the full
name of the API's provider type, with no `.txt` extension.

```text
META-INF/services/dev.mdma.qprotect.api.extension.QProtectAddon
```

Put the fully qualified name of **your provider** on its own line.

```text
dev.qtechnologies.example.Base64Addon
```

Java's `ServiceLoader` uses that line to find the entry point. Update it if you rename or
move the provider. Keep `register` free of side effects. The desktop inspects the class
argument to build the panel. When a job loads the add-on, the factory (`Base64Strings::new`)
receives an `ExtensionContext` and creates a transformer. You can register several transformers
from one provider.

### Declare the transformer

[Base64Strings.java](../examples/base64-strings/src/main/java/dev/qtechnologies/example/Base64Strings.java)
extends `AbstractClassTransformer`. The sample uses `example.base64` in three places. Each
annotation has a different job.

| Annotation | What it identifies |
| --- | --- |
| `@QProtectExtension` on the provider | The whole add-on and the API version it targets. |
| `@TransformerInfo` on the transformer | The individual transformer, its category (`type`), release status and completion message. |
| `@PropertyContainer` on the transformer | The group of settings. Its `id` is the literal key under `customConfiguration`. Its `name` labels the desktop panel. |

Give each transformer its own ID and settings container. Changing a container ID breaks the
connection to projects saved under the previous key.

### Define settings

Each instance field annotated with `@PropertyDefinition` represents one setting.
For example, the sample skips a
literal when `text.length() < minimumLength`.

```java
@PropertyDefinition(
    name = "Minimum length",
    description = "Leave shorter strings unchanged.",
    defaultValue = "1",
    minimum = 1,
    maximum = 65535,
    order = 1)
private int minimumLength;
```

The GUI shows a number control labeled **Minimum length**. The project saves
`"minimumLength": 15` as a JSON number. At run time the field contains the integer `15`.
If the project omits the setting, the annotation supplies `1`.

| Attribute | How to use it |
| --- | --- |
| `key` | Defaults to the Java field name. Set `key = "minimumLength"` if you rename the field and want to keep reading existing projects. |
| `name` and `description` | Set the label and hint in the desktop panel. You can change both without migrating project files. |
| `type` and `enumType` | `AUTO` infers the type from the field. For an explicit enum type, use the matching enum class, such as `enumType = Mode.class`. |
| `defaultValue` | Supply text in the annotation, even for numbers and booleans. Separate multiple set defaults with commas. |
| `minimum` and `maximum` | Set inclusive numeric bounds. In this example a configured value of `0` becomes `1`. |
| `order` | Lower values appear first in the panel. This only affects display order. |
| `hidden` | Set to `true` for a setting that should load from configuration without a visible control. |

Use `boolean` for switches, `int`, `long` or `double` for numbers, `String` for text and
`Set<String>` for a list of distinct strings. A concrete enum gives you a single choice and
a set of that enum gives you multiple choices. In JSON, write enum constants as strings and
sets as arrays.

The boolean key `enabled` supplies the main toggle. Connect it to execution explicitly.
The example starts disabled for a new project.

```java
@PropertyDefinition(defaultValue = "false")
private boolean enabled;

@Override
public boolean isEnabled() {
  return enabled;
}
```

### Process a class

1. **Construct** — Pass `ExtensionContext` to `super(context)`. qProtect binds the annotated
   fields after construction, so wait until initialization to use their configured values.
2. **Initialize** — For an enabled transformer, `doInitialization(IJarFile jar)` runs before the
   class visits. Call `super.doInitialization(jar)` to reset the counter. Build the selection
   rules here.
3. **Select** — Override `isExcluded(ClassNode owner)` to skip whole classes. Check individual
   methods and fields inside the class as shown below.
4. **Transform** — In `transformClass(IJarFile jar, ClassNode owner)`, edit the ASM tree in place.
   Return `true` if you changed the class. Call `recordTransformation()` for each item you want
   counted in the `{count}` completion message. The example counts literals, so a class can
   contribute several changes.
5. **Finish** — Override `doFinalization(IJarFile jar)` if you need to do work after the last class.

The base class exposes `context()` throughout the run. Use `classPool()` to look up classes,
`hierarchy()` for type relationships, `configuration().find(key)` to read a custom section,
`eventBus()` for events and `apiVersion()` to inspect the host API. For work that runs once
per pass, `registry.pass(...)` accepts a `Pass` factory with `onInit`, `onExecution` and
`onFinalize` hooks.

### Respect exclusions and inclusions

Declare `exclusions` and `inclusions` as annotated `Set<String>` fields to get the desktop
[class browser](exclusions.md). Use `TransformerScope` to combine those choices with project
rules and qProtect annotations.

```java
private TransformerScope scope;

@Override
public boolean doInitialization(IJarFile jar) {
  super.doInitialization(jar);
  scope = context().scope(getMeta(), exclusions, inclusions);
  return false;
}

@Override
public boolean isExcluded(ClassNode owner) {
  return scope.isExcluded(owner);
}

@Override
protected boolean transformClass(IJarFile jar, ClassNode owner) {
  boolean changed = false;
  for (MethodNode method : owner.methods) {
    if (scope.isExcluded(owner, method)) continue;
    if (encodeLiterals(method)) changed = true;
  }
  return changed;
}
```

An inclusion can reopen one method inside an excluded class. Checking only the class would
also change its other methods. For field edits, use `scope.isExcluded(owner, field)`.
In `SampleApp#plain()Ljava/lang/String;`, `()` selects the zero-argument overload and
`Ljava/lang/String;` is its JVM return descriptor.

### Adapt the example

Start by changing `encodeLiterals`. It walks a snapshot of the original instructions so that
inserted instructions are never processed twice. It checks the type of each `LDC` constant,
skips strings that cannot round-trip through UTF-8 and checks space for the new instructions.
The replacement leaves one `String` on the stack, just like the original load.

When you add instructions, account for stack depth and method size. Any classes referenced
by the generated code must be available to the output application. The sample uses only
JDK classes at runtime, so the output runs without the add-on JAR. Repeat the
[verification steps](#verify-the-result) after each change.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| No local panel | Restart the desktop. Run `jar tf` on the add-on and check for the service file and provider class. Check the provider name and the transformer's `@PropertyContainer`. |
| Missing `TransformerScope` or a linkage error | Check the build requirement above. Use a matching API, core and GUI. Remove older copies of the add-on and rebuild. |
| CLI and desktop give different results | Check the working directory, `-l` flag, installed JAR and selected project. Export a copy of the saved desktop project to run with `-c`. |
| Settings have no effect | Check the container ID under `customConfiguration`, the property keys, `isEnabled()` and any exclusion rules. Built-in settings live separately under `transformers`. |
| Output runs only with the add-on installed | Inspect the generated calls with `javap -c`. Replace references to add-on classes or supply the required library with the application. |
