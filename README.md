# qProtect 2.0.0

qProtect processes compiled Java and Android applications. Use the desktop app to choose files
and settings, or run the same JSON project from the command line.

[First project](configuration/getting-started.md) · [Desktop](desktop.md) ·
[Command line](configuration/command-line.md) · [Troubleshooting](troubleshooting.md)

## Start here

Use a **64-bit JDK 21**. Check `java -version` in the terminal you use to launch qProtect.
For the desktop app, put `qprotect-core-2.0.0.jar` and `qprotect-gui-2.0.0.jar` in the same
folder and keep both filenames unchanged.

```sh
java -jar qprotect-gui-2.0.0.jar
```

Under **General Settings → Input / Output**, choose the input and a different output path.
Check **Libraries** for missing dependencies. Enable the settings you want or import the
[example project](configuration/example-project.json). Select **Run** and test the resulting
archive in the same environment as the original.

### Prefer the command line?

Save the [example](configuration/example-project.json) as `project.json` next to the core JAR.
It assumes a Java 21 application with no external libraries. Adjust [project settings](configuration/project-settings.md)
for your application. From that directory, run the following command with your own input filename.

```sh
java -jar qprotect-core-2.0.0.jar --config project.json --input application.jar --output application-protected.jar
```

The CLI asks for an API key if none is saved. Remote processing sends application classes,
selected resources and dependency metadata to the service. Packaging and signing finish
on your machine. Check the client console for the final result.

## Guides

| Task | Guide |
| --- | --- |
| Save, import or export a project | [Desktop workflow](desktop.md) |
| Configure inputs, libraries, Android signing or Java runtimes | [Project settings](configuration/project-settings.md) |
| Update JSON or convert legacy TOML | [Migration and editor support](configuration.md) |
| Reuse settings between projects | [Templates](configuration/templates.md) |
| Keep names used by plugins, frameworks or reflection | [Selection rules](configuration/exclusions.md) |
| Understand generated names | [Dictionaries](configuration/dictionaries.md) |
| Look up a transformer and its options | [Transformer reference](configuration/transformers.md#find-a-transformer) |
| Test a release and check its size | [Packaging](protection.md) |
| Resolve an error or prepare a support report | [Troubleshooting](troubleshooting.md) |

See the [configuration index](configuration/README.md) for all project keys.
The [project schema](configuration.schema.json) and [template schema](template.schema.json)
use configuration format `1` with qProtect 2.0.0.
