# Configuration

[Home](../README.md) · [Desktop](../desktop.md) · [Migration](../configuration.md) · [Troubleshooting](../troubleshooting.md)

qProtect projects use JSON configuration files. A project defines the archives to process,
their dependencies, the protections to enable, and the classes or members to exclude.
The GUI and command line use the same configuration format.

For a first run, start with [Getting started](getting-started.md). To move an existing project
to qProtect 2.0.0, use [conversion and update](../configuration.md#quick-start).

| Page | What it covers |
| --- | --- |
| [Getting Started](getting-started.md) | Create a project and run your first configuration. |
| [Project Settings](project-settings.md) | Input/output paths, libraries, Java and Android runtimes, signing, and output controls. |
| [Dictionaries](dictionaries.md) | Generated names, presets, and custom dictionaries. |
| [Exclusions and Inclusions](exclusions.md) | The class browser, recursive rules, member selectors, and annotation patterns. |
| [Java Annotations](annotations.md) | Set up Maven or Gradle, select protections in source code, and override individual flow options. |
| [Transformer Settings](transformers.md) | Built-in transformers, available options, and defaults. |
| [Custom Transformers](custom-transformers.md) | Install an add-on or write one with the Java API and a working example. |
| [Templates](templates.md) | Reuse protection settings across projects. |
| [Command Line](command-line.md) | Run projects, override paths, generate defaults, and update configuration files. |

[Download the full 2.0.0 default configuration](example-project.json) to see all 17 transformer
sections. Each starts disabled. The [first project guide](getting-started.md#a-first-project)
shows which sample values to replace and how to enable string encryption.

## Which file should I use?

| File | Purpose |
| --- | --- |
| `project.json` | Your project, with input and output pairs and any dependencies. The filename is your choice. |
| `default-config.json` | A full reference generated with `--save-default-config`. Replace the sample paths and rules. |
| `template.json` | A partial set of settings to merge into an existing project. |

## How configuration works

Settings under `transformers` control individual protections. Each section has an `enabled`
switch. Sections such as `strings`, `numbers`, and `flow` also require individual options to
be selected. Enabling a section alone does not select those options.

Missing settings receive the bundled defaults. All transformer sections are disabled by
default. Supplied values, including `false`, `0`, and empty arrays, are preserved.

qProtect accepts `//` line comments and `/* ... */` block comments inside `.json` files.
Generated and updated configurations are written without comments.

## Configuration sections

| Area | Keys |
| --- | --- |
| Archives | `targets`, `libraries` |
| Target platform | `runtime`, `signing` |
| Generated names | `dictionary`, `customDictionaryPath`, `minimumDictionaryLength` |
| Target selection | `exclusions`, `inclusions` |
| Build controls | `seed`, `reportTransformerSizes`, `maxOutputBytes` |
| Protection settings | `transformers` |
| [Custom transformer settings](custom-transformers.md#define-settings) | `customConfiguration` |

`schemaVersion` identifies the configuration format. Its current value is `1`.
