<p align="center">
  <img src="assets/qprotect.png" width="92" height="92" alt="qProtect">
</p>

<h1 align="center">qProtect 2.0.0</h1>

<p align="center">
  Protect Java and Android applications from the desktop or command line.
</p>

<p align="center">
  <a href="#desktop"><strong>Desktop</strong></a> &nbsp;·&nbsp;
  <a href="#command-line"><strong>Command line</strong></a> &nbsp;·&nbsp;
  <a href="#guides">Guides</a> &nbsp;·&nbsp;
  <a href="troubleshooting.md">Troubleshooting</a> &nbsp;·&nbsp;
  <a href="#translations">Translations</a>
</p>

[![qProtect desktop with separate input and output JARs and the Run button at the bottom right](assets/desktop-project.png)](desktop.md#set-up-a-project)

## Quick start

Use a **64-bit JDK 21**. Run `java -version` to check your installation.
Copy your API key from [Profile Settings](https://qtechnologies.dev/dashboard#profile)
using the blue clipboard button. [See the sign-in screenshots →](desktop.md#sign-in-with-an-api-key)

### Desktop

Place `qprotect-core-2.0.0.jar` and `qprotect-gui-2.0.0.jar` in the same folder.
Keep both filenames unchanged and run this command from that folder.

```sh
java -jar qprotect-gui-2.0.0.jar
```

1. **Sign in** with your API key.
2. **Choose your files** under **General Settings → Input / Output**. Give the output a separate path.
3. **Add dependencies** under **Libraries** and enable the transformers you need.
4. Select **Run**, then test the output in its usual environment.

[Desktop guide](desktop.md) · [Import or export a project](desktop.md#import-save-or-export)

### Command line

Save the [full default configuration](configuration/example-project.json) as `project.json`
beside `qprotect-core-2.0.0.jar`. [Replace the sample paths and rules](configuration/getting-started.md#a-first-project),
set your target Java version and enable the transformers you want. All 17 start disabled.

```sh
java -jar qprotect-core-2.0.0.jar -c project.json
```

Paste your API key if prompted. You can also use a project exported from the desktop app.

[CLI options](configuration/command-line.md) · [Short example](configuration/getting-started.md#short-example)

> [!NOTE]
> Remote processing sends application classes, selected resources and dependency metadata
> to the service. Packaging and signing finish on your machine. Check the client console
> for the final result.

## Guides

| Guide | What you can do |
| --- | --- |
| [First project](configuration/getting-started.md) | Configure and test your first JAR. |
| [Project settings](configuration/project-settings.md) | Set up multiple inputs, libraries, Java runtimes and Android signing. |
| [Transformers](configuration/transformers.md#find-a-transformer) | Compare protections and find options for each transformer. |
| [Custom transformers](configuration/custom-transformers.md) | Build and install a local add-on with the Java API. |
| [Exclusions and inclusions](configuration/exclusions.md) | Keep names that frameworks, plugins or reflection depend on. |
| [Java annotations](configuration/annotations.md) | Use `@Include`, `@Exclude`, and `@TransformerOptions` in your source code. |
| [Dictionaries](configuration/dictionaries.md) | Choose how qProtect generates names. |
| [Templates](configuration/templates.md) | Reuse settings across projects. |
| [Migration](configuration.md) | Update JSON projects or convert legacy TOML files. |
| [Troubleshooting](troubleshooting.md) | Diagnose errors and prepare a support report. |

[Browse all configuration settings →](configuration/README.md)

## Translations

Choose a language to review its interface text or [help translate qProtect on Weblate](https://weblate.qtechnologies.dev/engage/qprotectv2/).

| Language | Progress |
| --- | :---: |
| **All languages** | [![Overall qProtect translation progress](https://weblate.qtechnologies.dev/widget/qprotectv2/svg-badge.svg)](https://weblate.qtechnologies.dev/engage/qprotectv2/) |
| [English (US)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/en_US/) · Source | [![English (US) translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/en_US/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/en_US/) |
| [Arabic](https://weblate.qtechnologies.dev/projects/qprotectv2/-/ar/) · العربية | [![Arabic translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/ar/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/ar/) |
| [Dutch](https://weblate.qtechnologies.dev/projects/qprotectv2/-/nl/) · Nederlands | [![Dutch translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/nl/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/nl/) |
| [Finnish](https://weblate.qtechnologies.dev/projects/qprotectv2/-/fi/) · Suomi | [![Finnish translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/fi/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/fi/) |
| [French](https://weblate.qtechnologies.dev/projects/qprotectv2/-/fr/) · Français | [![French translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/fr/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/fr/) |
| [German](https://weblate.qtechnologies.dev/projects/qprotectv2/-/de/) · Deutsch | [![German translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/de/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/de/) |
| [Italian](https://weblate.qtechnologies.dev/projects/qprotectv2/-/it/) · Italiano | [![Italian translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/it/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/it/) |
| [Polish](https://weblate.qtechnologies.dev/projects/qprotectv2/-/pl/) · Polski | [![Polish translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/pl/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/pl/) |
| [Portuguese (Brazil)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/pt_BR/) · Português do Brasil | [![Portuguese (Brazil) translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/pt_BR/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/pt_BR/) |
| [Russian](https://weblate.qtechnologies.dev/projects/qprotectv2/-/ru/) · Русский | [![Russian translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/ru/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/ru/) |
| [Spanish](https://weblate.qtechnologies.dev/projects/qprotectv2/-/es/) · Español | [![Spanish translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/es/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/es/) |
| [Turkish](https://weblate.qtechnologies.dev/projects/qprotectv2/-/tr/) · Türkçe | [![Turkish translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/tr/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/tr/) |
| [Welsh](https://weblate.qtechnologies.dev/projects/qprotectv2/-/cy/) · Cymraeg | [![Welsh translation status](https://weblate.qtechnologies.dev/widget/qprotectv2/-/cy/svg-badge.svg)](https://weblate.qtechnologies.dev/projects/qprotectv2/-/cy/) |
