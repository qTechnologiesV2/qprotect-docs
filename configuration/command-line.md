# Command line

[Configuration](README.md) · [Project settings](project-settings.md) · [Migration](../configuration.md)

Run `java -jar qprotect-core-2.0.0.jar` without arguments to print usage. Pass paths with
spaces in quotes. The examples assume the core JAR is in the current directory.

## Run a project

```sh
java -jar qprotect-core-2.0.0.jar --config project.json
```

| Option | Effect during a run |
| --- | --- |
| `-c`, `--config FILE` | Load a JSON project or an existing TOML configuration. Required for a run. |
| `-i`, `--input FILE` | Replace the input list. Repeat once per input. |
| `-o`, `--output FILE` | Replace the output list. Repeat in matching order. |
| `-p`, `--import-pom FILE` | Resolve Maven dependencies and add the resulting JARs to this run's libraries. |
| `-s`, `--seed NUMBER` | Override the project seed with a signed 64-bit integer. |
| `-k`, `--api-key KEY` | Supply and save an API key. The CLI otherwise uses a saved key or prompts. |
| `-l`, `--use-local-dir` | Use `./qProtect/` for application data. |

If prompted, copy the key from [Profile Settings](https://qtechnologies.dev/dashboard#profile)
using the [blue clipboard button](../desktop.md#sign-in-with-an-api-key) and paste it at the prompt.
The CLI saves the key. Using the prompt keeps it out of shell history. Keep application data
out of source control.

Each path flag replaces **its own list**. With only `--input`, the configured output list
still applies. Both lists must end up the same length. For example, to replace both pairs in
a multi-JAR project, run this as one command.

```sh
java -jar qprotect-core-2.0.0.jar -c project.json -i first.jar -o first-protected.jar -i second.jar -o second-protected.jar
```

## Generate defaults

```sh
java -jar qprotect-core-2.0.0.jar --save-default-config
```

Use uppercase `-S` for `--save-default-config`. This writes `default-config.json` in the
working directory and can replace a file with that name. The [full example](example-project.json)
contains the same settings. [Replace the sample values](getting-started.md#a-first-project) before use.

## Update a project

```sh
java -jar qprotect-core-2.0.0.jar --update-config project.json
```

`--config project.json --update-config` is equivalent. This fills missing defaults in an
existing JSON file and rewrites it without comments. Explicit values such as `false`, `0`
and `[]` survive. Convert TOML first. Keep a copy to review the changes.

## Override the random seed

```sh
java -jar qprotect-core-2.0.0.jar --config project.json -s 12345
```

Lowercase `-s 12345` is equivalent to `--seed 12345`. If your build lists `-s` under
`--save-default-config`, use the long options until you update.

If neither the flag nor the project sets a seed, the client logs a generated one. Record
it with the input, libraries and version when [reporting a failure](../troubleshooting.md).

## Import Maven dependencies

```sh
java -jar qprotect-core-2.0.0.jar --config project.json --import-pom pom.xml
```

This adds resolved dependencies, including transitive dependencies, to the current run.
The project file stays unchanged. For a fixed classpath, list the JARs under `libraries`.

## Convert a configuration

```sh
java -jar qprotect-core-2.0.0.jar --convert-config old.toml --config-output project.json
java -jar qprotect-core-2.0.0.jar --convert-config project.json --config-output template.json --template
```

Conversion accepts JSON or TOML. Choose a different destination ending in `.json`. An
existing destination can be replaced. `--template` extracts [portable settings](templates.md).

Generation, update and conversion are separate operations. Each returns before authentication
and processing. Run one at a time. Conversion checks the project structure, while the
installed transformer implementations validate their own options during execution.

## Application data

| Environment | Directory |
| --- | --- |
| Windows | `%APPDATA%\qProtect`, with the user home as the fallback base |
| macOS | `~/Library/Application Support/qProtect` |
| Linux | `~/qProtect` |
| CLI with `--use-local-dir` | `./qProtect` |

The GUI stores named projects under `configs/v2/` and local templates under `templates/v2/`
inside this directory. The CLI still resolves relative archive paths from the process
working directory. When moving a project to another machine, review any absolute paths
and the stored key for the account running the command.
