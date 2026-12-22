# Desktop workflow

[Home](README.md) · [Project settings](configuration/project-settings.md) · [Troubleshooting](troubleshooting.md)

## Open the app

Keep `qprotect-core-2.0.0.jar` and `qprotect-gui-2.0.0.jar` together. From their folder, run
`java -jar qprotect-gui-2.0.0.jar` without arguments. Supplying arguments opens the CLI path.

Use a 64-bit JDK 21. The GUI includes JavaFX for Windows x64, Linux x64 and ARM64, and
macOS Intel and Apple Silicon. Linux also needs a graphical desktop with GTK.

## Sign in with an API key

Open [Profile Settings](https://qtechnologies.dev/dashboard#profile) and sign in to your
qTechnologies account. You can also get there from **Find your API key in the dashboard**
on the qProtect sign-in screen.

Under **Account Information**, click the **blue clipboard** at the right of **API Key**.
It copies the key while it stays hidden.

<p align="center">
  <img src="assets/dashboard-api-key.png" width="640" alt="Dashboard API Key field with the blue copy button to the right of the eye icon">
</p>

> [!CAUTION]
> **Regenerate Key** invalidates the current key. Use the clipboard to copy it.
> Keep your key out of screenshots, chat and project files.

Back in qProtect, paste the key into **API key** and click **Sign in** or press **Enter**.

<p align="center">
  <img src="assets/desktop-sign-in.png" width="484" alt="qProtect sign-in screen with the API key field above Sign in and the dashboard link below">
</p>

## Set up a project

1. Open **General Settings**. Under **Input / Output**, select the original archive and
   a separate destination. A new project starts with both fields blank.
2. Choose **Add target** if two JARs need shared mappings. Give each a distinct output.
   If a JAR is only needed to resolve references, add it under **Libraries** instead.
3. Set the target Java version for the application. For an APK or AAB, use one input and
   check the [Android runtime and signing settings](configuration/project-settings.md).
4. Select the transformer options you need. **Exclusions** lets you browse input classes
   and members. Review the [rule examples](configuration/exclusions.md) before applying a
   broad pattern.
5. Give the project a name and choose **Project → Save project**. Select **Run**.
   Wait for the final message in the console, then launch the output in its normal host.

In this example, qProtect reads `application.jar` and writes `application-protected.jar`.
The original JAR stays in place.

![General Settings showing separate input and output JARs, with Project and Run at the bottom right](assets/desktop-project.png)

## Import, save or export

| Action | Where your settings go |
| --- | --- |
| **Import project…** | Loads JSON or legacy TOML into the editor and uses the filename as the suggested project name. The source stays in place. |
| **Save project** | Writes a named JSON copy under `configs/v2/`. Choose the saved name in the project picker to reopen it. |
| **Export project…** | Writes a full project to the location you choose. Check for private paths and signing credentials before sharing. |
| **Templates → Create from Current** | Keeps reusable settings for another project. See [what templates include](configuration/templates.md). |

The [application data directory](configuration/command-line.md#application-data) depends on your
operating system. The GUI and CLI read the same JSON format. Export a copy when moving a
desktop project to a build machine and check all relative paths from the new launch directory.
