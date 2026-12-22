# Configuration and migration

[Home](README.md) · [Configuration index](configuration/README.md) · [CLI reference](configuration/command-line.md)

## Quick start

For a new project, use [the example](configuration/example-project.json) or create one
in the [desktop app](desktop.md). Existing projects can be opened as JSON or legacy TOML.
The release number is **2.0.0**. Leave `schemaVersion` at `1`.

### Convert an existing project

Choose a destination different from the source. An existing JSON destination may be replaced.

```sh
java -jar qprotect-core-2.0.0.jar --convert-config old.toml --config-output project.json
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
java -jar qprotect-core-2.0.0.jar --update-config project.json
```

qProtect fills missing settings and rewrites the file without comments. Objects merge
by key. Arrays replace whole lists. An explicit `[]`, `false` or `0` is preserved.
Check any default library paths or selection rules added by the update.

Loading a file alone leaves it unchanged. The reader accepts line and block comments.
Use double quotes, real JSON booleans and whole numbers for integer settings. Remove
trailing commas, duplicate keys and `null` values.

## Editor support

Download [configuration.schema.json](configuration.schema.json) and
[template.schema.json](template.schema.json) into the same folder. The template schema
references the project schema. For example, with both files in a `schemas` folder in your
workspace, add these associations to VS Code workspace settings.

```json
{
  "json.schemas": [
    {"fileMatch": ["project.json"], "url": "./schemas/configuration.schema.json"},
    {"fileMatch": ["template.json"], "url": "./schemas/template.schema.json"}
  ]
}
```

Set the association in the editor. An extra `$schema` field inside the project itself
is rejected as an unknown project option. Editor validation can check property names
and types. qProtect still checks files, runtimes and option compatibility when it runs.

## Output backups

If `application.jar` already exists, qProtect moves it to `application.jar-BACKUP.1`
before publishing the new archive. Further backups use the next available number. This
also applies to APK and `.qmap` mapping outputs. Keep the matching archive and mapping file
together when investigating a release.

The [size budget](protection.md#compact-protection-and-size-budgets) is checked before
archives are replaced. Multiple destinations are published in sequence. Check each file if
the run stops partway through publication.
