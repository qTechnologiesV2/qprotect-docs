<p align="center">
  <img src="assets/qprotect.png" width="112" height="112" alt="qProtect">
</p>

<h1 align="center">qProtect 2.0.0</h1>

<p align="center">Protect Java and Android applications from the desktop or command line.</p>

<p align="center">
  <a href="https://weblate.qtechnologies.dev/engage/qprotectv2/"><img src="https://weblate.qtechnologies.dev/widget/qprotectv2/svg-badge.svg" alt="Overall qProtect translation progress"></a>
</p>

<p align="center">
  <a href="configuration/getting-started.md">First project</a> ·
  <a href="desktop.md">Desktop</a> ·
  <a href="configuration/command-line.md">Command line</a> ·
  <a href="#guides">All guides</a> ·
  <a href="troubleshooting.md">Troubleshooting</a> ·
  <a href="#translations">Translations</a>
</p>

## Start here

The desktop app and CLI read the same JSON project. You can set up a project in the app,
export it and reuse it in a build.

Use a **64-bit JDK 21**. Check `java -version` in the terminal you use to launch qProtect.
For the desktop app, put `qprotect-core-2.0.0.jar` and `qprotect-gui-2.0.0.jar` in the same
folder and keep both filenames unchanged.

```sh
java -jar qprotect-gui-2.0.0.jar
```

Copy your API key from [Profile Settings](https://qtechnologies.dev/dashboard#profile),
paste it into qProtect and click **Sign in**. [See the sign-in screenshots](desktop.md#sign-in-with-an-api-key).

Under **General Settings → Input / Output**, choose the input and a different output path.
Check **Libraries** for missing dependencies. Enable the settings you want or import the
[example project](configuration/example-project.json). Select **Run** and test the resulting
archive in the same environment as the original.

[![qProtect desktop showing an example project with separate input and output files](assets/desktop-project.png)](desktop.md#set-up-a-project)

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
| Update JSON or convert legacy TOML | [Configuration and migration](configuration.md) |
| Reuse settings between projects | [Templates](configuration/templates.md) |
| Keep names used by plugins, frameworks or reflection | [Selection rules](configuration/exclusions.md) |
| Understand generated names | [Dictionaries](configuration/dictionaries.md) |
| Look up a transformer and its options | [Transformer reference](configuration/transformers.md#find-a-transformer) |
| Test a release and check its size | [Packaging](protection.md) |
| Resolve an error or prepare a support report | [Troubleshooting](troubleshooting.md) |

See the [configuration index](configuration/README.md) for all project keys.

## Translations

The badge at the top shows overall progress for the **qProtect interface**.
[English (United States)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/en_US/) is the source language. [![English (United States) translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/en_US/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/en_US/)

Select a language to review its strings on Weblate.

| Language | Progress | Language | Progress |
| --- | :---: | --- | :---: |
| [Arabic](https://weblate.qtechnologies.dev/projects/qprotectv2/-/ar/) | [![Arabic translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/ar/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/ar/) | [Polish](https://weblate.qtechnologies.dev/projects/qprotectv2/-/pl/) | [![Polish translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/pl/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/pl/) |
| [Dutch](https://weblate.qtechnologies.dev/projects/qprotectv2/-/nl/) | [![Dutch translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/nl/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/nl/) | [Portuguese (Brazil)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/pt_BR/) | [![Portuguese (Brazil) translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/pt_BR/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/pt_BR/) |
| [Finnish](https://weblate.qtechnologies.dev/projects/qprotectv2/-/fi/) | [![Finnish translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/fi/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/fi/) | [Russian](https://weblate.qtechnologies.dev/projects/qprotectv2/-/ru/) | [![Russian translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/ru/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/ru/) |
| [French](https://weblate.qtechnologies.dev/projects/qprotectv2/-/fr/) | [![French translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/fr/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/fr/) | [Spanish](https://weblate.qtechnologies.dev/projects/qprotectv2/-/es/) | [![Spanish translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/es/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/es/) |
| [German](https://weblate.qtechnologies.dev/projects/qprotectv2/-/de/) | [![German translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/de/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/de/) | [Turkish](https://weblate.qtechnologies.dev/projects/qprotectv2/-/tr/) | [![Turkish translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/tr/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/tr/) |
| [Italian](https://weblate.qtechnologies.dev/projects/qprotectv2/-/it/) | [![Italian translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/it/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/it/) | [Welsh](https://weblate.qtechnologies.dev/projects/qprotectv2/-/cy/) | [![Welsh translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/cy/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/cy/) |

[Help translate qProtect](https://weblate.qtechnologies.dev/engage/qprotectv2/)
