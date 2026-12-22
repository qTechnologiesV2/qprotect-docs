# Getting started with qProtect 2.0.0

[Desktop workflow](../desktop.md) · [Configuration](README.md) · [Command line](command-line.md) · [Troubleshooting](../troubleshooting.md)

Use a 64-bit JDK 21. Check `java -version` before launching. The `runtime.java` project
setting tells qProtect which Java classes to resolve for your application.

## Set up a working directory

Put `qprotect-core-2.0.0.jar` and your input JAR in one directory. Run the commands
below from that directory so the relative paths resolve consistently.

## A first project

Download [example-project.json](example-project.json) and save it as `project.json`.
It contains the full qProtect 2.0.0 defaults. You can also [generate the same settings](command-line.md#generate-defaults)
with your installed version.

1. Replace `input.jar` and `output.jar` in `targets` with your own paths.
2. Set `runtime.java` to the Java version your application uses. The default is `8`.
3. Replace the sample Windows paths in `libraries` with your dependency JARs or directories.
   Use `[]` if you have no external dependencies.
4. Replace or clear the `com.example` rules in `exclusions` and `inclusions` at the project
   root and in the transformers you plan to use.
5. All 17 transformers start disabled. To try string encryption, set `enabled` and
   `aesEncryption` to `true` under `transformers.strings`.

### Short example

For a Java 21 JAR without external dependencies, you can also save this shorter project
as `project.json`. It enables AES string encryption.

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

Replace `application.jar` with your input filename and choose a separate output path.

## Run the project

**Desktop.** Put `qprotect-gui-2.0.0.jar` beside the core JAR and launch it with
`java -jar qprotect-gui-2.0.0.jar`. [Sign in](../desktop.md#sign-in-with-an-api-key),
choose **Project → Import project…**, open `project.json` and press **Run**.
Use **Save project** to keep it in the [project picker](command-line.md#application-data).

**Command line.** Run the following command from the project directory.

```sh
java -jar qprotect-core-2.0.0.jar --config project.json
```

If the CLI asks for an API key, copy it from [Profile Settings](https://qtechnologies.dev/dashboard#profile)
and paste it at the prompt.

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
