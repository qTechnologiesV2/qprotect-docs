# Getting started with qProtect 2.0.0

[Desktop workflow](../desktop.md) · [Configuration](README.md) · [Command line](command-line.md) · [Troubleshooting](../troubleshooting.md)

Use a 64-bit JDK 21. Check `java -version` before launching. The `runtime.java` project
setting tells qProtect which Java classes to resolve for your application.

## Set up a working directory

Put `qprotect-core-2.0.0.jar`, your input JAR and [example-project.json](example-project.json)
in one directory. Rename the example to `project.json`. Run the commands below from that
directory so the relative paths resolve consistently.

**Desktop.** Put `qprotect-gui-2.0.0.jar` beside the core JAR. Run
`java -jar qprotect-gui-2.0.0.jar` without arguments and import `project.json`. For a new
project, choose both files under **Input / Output**. The empty inputs are intentional.
Use **Save project** to keep an imported project in the [project picker](command-line.md#application-data).

**CLI.** The short example below is sufficient. For a reference containing every default, run
`java -jar qprotect-core-2.0.0.jar --save-default-config` in a scratch directory with the core JAR.
This writes `default-config.json` with sample targets, library paths and selection rules.

## A first project

Save this as `project.json`:

```json
{
  "schemaVersion": 1,
  "targets": [
    {"input": "application.jar", "output": "application-protected.jar"}
  ],
  "runtime": {"java": 21},
  "libraries": [],
  "exclusions": [],
  "inclusions": [],
  "transformers": {
    "strings": {
      "enabled": true,
      "aesEncryption": true,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

Change `application.jar` to your input file and choose the output filename. Set `runtime.java`
to the Java runtime used to resolve your application's classes. Add dependency JARs or their
containing directories to `libraries` when your application references external code.

This example enables AES string encryption. Missing transformer sections remain disabled.
It is also available as [example-project.json](example-project.json).

## Run the project

```sh
java -jar qprotect-core-2.0.0.jar --config project.json
```

If the CLI asks for an API key, copy it from [Profile Settings](https://qtechnologies.dev/dashboard#profile)
and paste it at the prompt. In the GUI, [sign in](../desktop.md#sign-in-with-an-api-key),
select the project and press **Run**.

Check the console to confirm that qProtect wrote the new output before you test it.
Launch it the same way you launch the original. For a plugin or mod, check that the host
discovers and loads it. For a multi-target project, test the full set of output JARs.

Add further protections using [Transformer Settings](transformers.md). For frameworks,
reflection, or externally called APIs, configure [exclusions](exclusions.md) for the names
and behavior that those external consumers require.

## Keep the project up to date

```sh
java -jar qprotect-core-2.0.0.jar --update-config project.json
```

Updating fills missing defaults and rewrites the JSON in place. It removes comments.
Make a copy first if you need to keep them. Loading a project leaves the file unchanged.

The full defaults contain example library paths. Check newly added settings after an update,
particularly if your project previously omitted `libraries` or scope settings.

## JSON syntax

Use booleans such as `true`, numeric values such as `21`, and arrays such as `[]` directly.
Enum choices use their exact, case-sensitive names, such as `"METHOD_REFERENCES"`.

qProtect accepts line and block comments. Trailing commas, duplicate keys, `null` values, and
multiple JSON documents in one file are rejected. Configuration files use the `.json` extension.
