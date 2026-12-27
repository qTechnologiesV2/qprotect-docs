# Configuration and migration

[Home](README.md) · [Configuration index](configuration/README.md) · [CLI reference](configuration/command-line.md)

## Quick start

For a new project, use the [full default configuration](configuration/example-project.json) or create one
in the [desktop app](desktop.md). Existing projects can be opened as JSON or legacy TOML.
When upgrading from 2.0.0 to **2.0.1**, keep your existing JSON project and leave `schemaVersion` at `1`.

### Convert an existing project

Choose a destination different from the source. An existing JSON destination may be replaced.

```sh
java -jar qprotect-core-2.0.1.jar --convert-config old.toml --config-output project.json
```

Review the result before the first run. Input and output lists become ordered pairs under
`targets`. Check for missing paths, especially if the old lists had different lengths.

| Older setting | JSON location |
| --- | --- |
| `input` and `output`, or `inputs` and `outputs` | `targets` with one `input` and `output` per entry |
| `projectJavaVersion` and `androidApiLevel` | `runtime.java` and `runtime.android` |
| `signApk` and keystore settings | `signing.enabled` and the remaining `signing` fields |
| `transformerConfiguration` | `transformers`, using the [current section names](configuration/transformers.md#find-a-transformer) |

### Update JSON

Keep a copy of the original and run the update on an existing JSON file.

```sh
java -jar qprotect-core-2.0.1.jar --update-config project.json
```

qProtect fills missing settings and rewrites the file without comments. Objects merge
by key. Arrays replace whole lists. An explicit `[]`, `false` or `0` is preserved.
Check any default library paths or selection rules added by the update.

Loading a file alone leaves it unchanged. The reader accepts line and block comments.
Use double quotes, real JSON booleans and whole numbers for integer settings. Remove
trailing commas, duplicate keys and `null` values.

## Output backups

If `application.jar` already exists, qProtect moves it to `application.jar-BACKUP.1`
before publishing the new archive. Further backups use the next available number. This
also applies to APK and `.qmap` mapping outputs. Keep the matching archive and mapping file
together when investigating a release.

The [output size limit](configuration/project-settings.md#output-size-limit) is checked before
archives are replaced. Multiple destinations are published in sequence. Check each file if
the run stops partway through publication.
