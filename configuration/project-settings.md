# Project settings

[Configuration](README.md) · [CLI overrides](command-line.md#run-a-project) · [Output size limit](#output-size-limit)

These settings belong at the top level of the project file. Transformer-specific settings
live under `transformers`.

## Input and output archives

`targets` is an ordered array of input/output pairs:

```json
{
  "targets": [
    {"input": "application.jar", "output": "application-protected.jar"},
    {"input": "module.jar", "output": "module-protected.jar"}
  ]
}
```

Archives listed here are processed together. Each entry contains exactly `input` and `output`,
both strings. Empty paths can be retained while editing, but must be filled before execution.
An empty `targets` array explicitly clears the archive list.

For a run, supply at least one pair. Use distinct inputs and distinct output destinations.
An output cannot overwrite any input, even one in a different pair. qProtect compares
canonical paths. Process an APK or AAB on its own. The packer also requires a single input.

Use multiple JAR targets when code in one JAR refers to code that qProtect should also
process in another. Put external APIs and other read-only dependencies in `libraries`.

Relative paths are resolved from the process working directory, including when the config file
is stored elsewhere. In JSON, escape Windows backslashes, such as `"C:\\build\\application.jar"`.

Existing JAR, APK, and mapping outputs receive numbered backups such as
`application-protected.jar-BACKUP.1`. Further backups use the next available number.
See [output backups](../configuration.md#output-backups) for publication and recovery.

## Libraries

`libraries` supplies dependencies for resolving classes referenced by your inputs:

```json
{
  "libraries": ["libs", "dependencies/framework.jar"]
}
```

Entries can be individual JARs or directories searched recursively for JARs. Library archives
are not obfuscation targets. Add an archive to `targets` if it must also be processed.
Use `"libraries": []` when no external dependencies are required. Generated defaults contain
example paths that should be replaced or cleared.

## Java and Android runtimes

```json
{
  "runtime": {"java": 21, "android": 0}
}
```

| Setting | Bundled default | Meaning |
| --- | --- | --- |
| `runtime.java` | `8` | Java runtime used for class resolution. Available versions: `8`, `9`, `11`, `17`, `21`, `23`, `25`. |
| `runtime.android` | `0` | Android API level for Android inputs. Available levels: `21`, `28`, `30`, `33`, `36`. Zero or a negative value selects API 36 automatically. |

Android API selection is ignored for ordinary JAR inputs. Runtime selection supplies class
information; it does not convert your application to an older Java bytecode version.

## APK signing

```json
{
  "signing": {
    "enabled": true,
    "keystorePath": "release.jks",
    "keystorePassword": "replace-with-keystore-password",
    "keyAlias": "release",
    "keyPassword": "replace-with-key-password"
  }
}
```

| Setting | Default | Meaning |
| --- | --- | --- |
| `enabled` | `false` | Sign APK outputs after processing. |
| `keystorePath` | `""` | Signing keystore path. An empty path selects the built-in test key. |
| `keystorePassword` | `""` | Password for the keystore. |
| `keyAlias` | `""` | Alias of the private key to use. |
| `keyPassword` | `""` | Password for that private key. |

Signing settings do not sign ordinary JAR outputs. The values above are placeholders; use the
keystore and key assigned to your application. Templates exclude keystore paths and credentials.
A full project can contain both passwords in plain text. Review it before sharing.

## Build controls

| Setting | Default | Meaning |
| --- | --- | --- |
| `schemaVersion` | `1` | Configuration format version. |
| `seed` | Omitted | Signed 64-bit seed for reproducible random choices. If omitted, qProtect generates and logs a seed. |
| `reportTransformerSizes` | `false` | Report raw and compressed class sizes before and after each transformer. Adds processing work. |
| `maxOutputBytes` | `0` | Combined output archive byte limit. Zero disables the limit. |

Reuse a logged seed with the same inputs, configuration, and qProtect version to reproduce
random choices. Native compilers, signing, and other external tools can introduce differences
outside those random choices.

### Output size limit

To cap the combined size of all output archives at 20 MiB, set `maxOutputBytes` at the
project root. For example, two outputs of 12 MiB and 9 MiB would exceed this limit.

```json
{
  "maxOutputBytes": 20971520
}
```

Use a nonnegative whole number of bytes. qProtect checks the total after signing and
before replacing any archives. If the total exceeds the limit, the previous files stay
in place. Set the limit to `0` to disable it.

To find out which transformer increased class sizes, set `reportTransformerSizes` to
`true`. The report measures classes only. Resources, ZIP headers and signatures also
contribute to the final archive size.

## Extension settings

Each local add-on stores its settings under `customConfiguration` using its property container
ID. For example, Base64 Strings reads `minimumLength` from the object named `"example.base64"`.
Keep the dot in the key. See [Custom transformers](custom-transformers.md#run-the-demo)
for a complete project and instructions for installing the JAR.
