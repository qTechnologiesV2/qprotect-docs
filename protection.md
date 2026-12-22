# Packaging and release checks

[Home](README.md) · [Project settings](configuration/project-settings.md) · [Troubleshooting](troubleshooting.md)

## Framework entrypoints and the packer

Use a single input for the [packer](configuration/transformers.md#packer). Confirm the original
archive starts before changing your project. For a standard application, check its manifest
entry point. For a plugin or mod, keep its loader metadata and test in the actual host.

Add the matching platform API to `libraries`. A dependency used for resolution stays separate
from the output. Check entry points and names that other code loads by reflection. The
[selection guide](configuration/exclusions.md) covers class, method and field rules.

## Compact protection and size budgets

To compare class sizes and limit all output archives together to 20 MiB, merge the following
settings into the root of your project.

```json
{
  "reportTransformerSizes": true,
  "maxOutputBytes": 20971520
}
```

`reportTransformerSizes` adds processing time. It measures class sizes during transformation.
Resources, ZIP headers and signing can change the finished archive size. Use the finished files
to compare releases.

`maxOutputBytes` applies to the combined staged archives after signing. Zero disables the limit.
When the limit is exceeded, existing output archives stay in place. Check the console before
testing a file left by an earlier run.

## Before distributing the output

- Test startup, resource loading, framework discovery and calls that use reflection.
- For multiple targets, test the matching set of outputs together.
- Check every platform you plan to support, including native library loading where applicable.
- Record the input version, qProtect version, project and random seed. Keep any mappings private.
