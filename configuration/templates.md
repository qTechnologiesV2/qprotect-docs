# Templates

[Configuration](README.md) · [Template schema](../template.schema.json) · [GUI storage](command-line.md#application-data)

Templates reuse protection settings across projects. A template is a partial JSON configuration:
it changes only the settings supplied in the template. Apply it from the GUI's **Templates** page.

## Example template

```json
{
  "schemaVersion": 1,
  "transformers": {
    "strings": {
      "enabled": true,
      "aesEncryption": true,
      "polymorphicEncryption": true
    },
    "numbers": {
      "enabled": true,
      "encryptNumbers": true,
      "compactProtection": true,
      "maxNumberGrowthBytes": 256
    }
  }
}
```

This enables the specified string and number protections. Unspecified project settings remain
unchanged. If the project already has other string options enabled, this template does not turn
them off; include explicit `false` values to disable them.

## Portable settings

| Included | Kept in the project rather than exported in a template |
| --- | --- |
| Runtime selection | Input and output paths |
| Dictionary preset and minimum name length | Library paths |
| Global exclusions and inclusions | Custom dictionary file path |
| Transformer options and their scopes | Keystore path and credentials |
| Random seed and output controls | |
| `signing.enabled` | |
| Extension settings in `customConfiguration` | |

A template selecting `dictionary: "custom"` uses the project's custom dictionary path. Configure
that file for each machine. Similarly, verify the project's signing credentials before running a
template that enables APK signing.

Before sharing a template, review the exported JSON. Transformer and extension settings can
contain machine-specific values, including local tool paths. A portable export only filters
the known project fields described above.

## Merge behavior

Objects merge by key. Arrays replace their previous values, including when the supplied array
is empty. Supplied `false`, `0`, and empty strings are also applied.

For example, this template replaces the complete flow inclusion list and clears its exclusions:

```json
{
  "transformers": {
    "flow": {
      "exclusions": [],
      "inclusions": ["com.example.internal.**"]
    }
  }
}
```

It does not enable Flow or limit it to that inclusion list by itself. Use
`"exclusions": ["**"]` instead of an empty list if only the included targets should be processed.

## Create a template from a project

Export a local template from the GUI, or extract portable settings with the CLI:

```sh
java -jar qprotect-core-2.0.0.jar --convert-config project.json --config-output template.json --template
```

The project is left unchanged. The template uses the same transformer section names as a full
project and can be edited in a text editor.
