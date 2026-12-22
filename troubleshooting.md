# Troubleshooting

[Home](README.md) · [Desktop](desktop.md) · [Command line](configuration/command-line.md)

Start with the first error in the client console. A warning can refer to a method that
qProtect skipped earlier. The last completed step may be unrelated to the error.

## Starting qProtect

| Symptom | What to check |
| --- | --- |
| The GUI cannot find the core | Put `qprotect-core-2.0.0.jar` beside `qprotect-gui-2.0.0.jar` and keep both filenames unchanged. |
| The GUI displays command-line help | Start the GUI JAR without arguments. |
| Unsupported Java version | Check `java -version` in the same terminal. Use a 64-bit JDK 21. Changing `runtime.java` only changes the classpath used for your application. |
| qProtect rejects my API key | [Copy the current key](desktop.md#sign-in-with-an-api-key) from your profile and try again. Regenerating a key invalidates the previous one. |
| A saved project is missing | Check the [application data folder](configuration/command-line.md#application-data). After importing a file, choose **Save project** to add it to the picker. |

## Input files and dependencies

**Input file not found or incomplete target.** Fill in both paths for every target. Relative
paths start in the directory where you run the command. Use distinct outputs and avoid
overwriting any input.

**Missing class in hierarchy.** Find the dependency that provides the missing type. Add
the matching version under **Libraries**. Check the configured Java runtime or Android
API level if the missing type belongs to the platform.

**Invalid library symbols or too many library names.** Check that you have the latest
compatible build. Review the library list for directories containing unrelated JARs or
multiple versions. Keep dependencies required by your application.

**Failed to analyze method.** Record the class, method and following warning. If processing
stops, include the first error and any `Caused by` lines as well.

## Connection and job status

**“Obfuscation is currently unavailable because the backend is disconnected.”**
The app has no active connection to the service. Save your project, check your internet
connection and reopen qProtect. If the banner stays red after you sign in, include the
first connection error and the time it occurred when contacting support. Leave out your API key.

- If the service requests a newer client, update the core and desktop app together.
- If the worker connection drops, allow up to 30 seconds for the client to reconnect.
  If recovery fails, check your connection and start a fresh run.
- If processing is unavailable, record the time, time zone and the node name shown by
  the client. Include these details in your support request.

## Output and native builds

Compilation, packaging and signing finish on your machine. Check the local console for
compiler messages, missing tools, file permissions, signing problems or a
[size limit](configuration/project-settings.md#output-size-limit). An existing output may
belong to an earlier run. Check its timestamp and any backup message.

For a native build, confirm the selected platform matches the operating system and CPU of
the JVM that will load the output. Check local tool paths on the build machine.

## Contacting support

Include your qProtect version, operating system, Java version, run time with time zone,
random seed, first error and any stack trace. A small project that reproduces the problem
can help. Remove keys, signing passwords, private paths and proprietary code before sharing.
