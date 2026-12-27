# Transformer Settings

[Configuration](README.md) · [Find a transformer](#find-a-transformer) ·
[Selection rules](exclusions.md) · [Output size limit](project-settings.md#output-size-limit)

This reference covers the 17 sections under `transformers` in the
[2.0.1 default configuration](command-line.md#generate-defaults).
Each section has an `enabled` switch. All start disabled. Some sections also require a choice
of operations. Look up the JSON key in the [section table](#find-a-transformer) and check
the defaults before copying an example into an existing project.

For local add-ons and the Java API, see [Custom transformers](custom-transformers.md).

## Where to put the settings

Transformer sections go inside the top-level `transformers` object in your project file.
Here is a complete project with String Encryption and Number Encryption enabled:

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
    },
    "numbers": {
      "enabled": true,
      "encryptNumbers": true,
      "compactProtection": true,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

Replace the input/output filenames and Java version with your own. Add your dependencies to
`libraries` when needed. See [Getting Started](getting-started.md) for running a project.

**The examples below show only the transformer part of a project.** When using one:

1. Find the existing `transformers` object in your project.
2. Add or replace the named section inside it, such as `strings` or `renamer`.
3. Keep the other sections you want to use. Separate neighboring sections with a comma.

Use one `transformers` object containing all your chosen sections. Do not paste a second
`transformers` key into the same project. Keep your existing `targets`, `libraries`, and other
project settings.

## Settings shared by every transformer

| Setting | What you enter | What it does |
| --- | --- | --- |
| `enabled` | `true` or `false` | Turns this transformer on or off. Every transformer defaults to off. |
| `exclusions` | An array of patterns | Skips matching classes or members for this transformer. |
| `inclusions` | An array of patterns | Allows matching targets even when a matching exclusion would otherwise skip them. |

An empty array is written as `[]`. To process all otherwise eligible input code, clear the scope
lists: use `"exclusions": []` and `"inclusions": []`, and check your global exclusions as well.

**An inclusion list by itself does not mean "only protect these classes."** To select only a
package, exclude everything first, then include that package:

```json
{
  "transformers": {
    "flow": {
      "enabled": true,
      "flattening": true,
      "exclusions": ["**"],
      "inclusions": ["com.example.internal.**"]
    }
  }
}
```

`**` means everything. `com.example.internal.**` means the classes in that package and its
subpackages. Replace that example with your application's actual package name. This example
will make no changes if your application has no matching package.

You can make these selections in the class browser instead of writing patterns manually.
[Exclusions and Inclusions](exclusions.md) explains classes, methods, fields, and recursive rules.

Some transformers also have switches or option lists inside their section. For example,
`strings.enabled` turns on the string section, while `strings.aesEncryption` selects AES string
protection. Always select the protection you want as well as enabling its section.

qProtect chooses the execution order. Rearranging sections in the JSON file does not change it.

## A few useful terms

| Term | Meaning in this page |
| --- | --- |
| Class | A Java type, such as `Account` or `PaymentService`. |
| Method | A function inside a class, such as `calculateTotal()`. |
| Field | A value stored on an object or class, such as `account.balance`. |
| Parameter | A value passed into a method, such as `quantity` in `buy(quantity)`. |
| Return value | The result a method gives back to its caller. |
| Local variable | A temporary value used inside a method. |
| Runtime | The time when your protected program is actually running. |
| Decompiler | A tool that tries to reconstruct readable Java from compiled classfiles. |

## Find a transformer

| Transformer | What it mainly changes | Configuration section |
| --- | --- | --- |
| [Renamer](#renamer) | Readable class and member names | `renamer` |
| [String Encryption](#string-encryption) | Text constants in your code | `strings` |
| [Number Encryption](#number-encryption) | Number constants and calculations | `numbers` |
| [Reference Encryption](#reference-encryption) | How method and field targets are resolved | `references` |
| [Call Graph Flattening](#call-graph-flattening) | How calls are routed between methods | `callGraphFlattening` |
| [Control Flow](#control-flow) | The execution paths inside a method | `flow` |
| [Method Inliner](#method-inliner) | Method boundaries | `inliner` |
| [Parameter Obfuscation](#parameter-obfuscation) | How values are passed into methods | `parameterObfuscation` |
| [Return Value Obfuscation](#return-value-obfuscation) | How methods pass results back | `returnValueObfuscation` |
| [Local Variable Transformer](#local-variable-transformer) | How temporary integer values are stored | `locals` |
| [Access Mutator](#access-mutator) | Visibility flags such as `private` and `public` | `accessMutator` |
| [Debug Stripper](#debug-stripper) | Debugging and source metadata | `debugStripper` |
| [Member Shuffler](#member-shuffler) | The order of method and field declarations | `shuffle` |
| [Annotation Encryption](#annotation-encryption) | Values stored in annotations | `annotationEncryption` |
| [Type Obfuscation](#type-obfuscation) | How eligible constants are loaded | `typeObfuscation` |
| [Native Virtualizer](#native-virtualizer) | Where selected Java method bodies execute | `virtualizer` |
| [Packer](#packer) | How application classes are stored and loaded | `packer` |

## Renamer

**Use this to replace meaningful names with generated names.** A name such as
`com.example.accounts.AccountManager` tells a reader what a class probably does. Renaming can
replace its package and class name, as well as names of its fields and methods.

For example, a class named `AccountManager` might receive a name such as `a`, and its method
`calculateBalance()` might become `b()`. These names are illustrations; the actual names depend
on the selected dictionary and naming settings. Calls between processed classes are updated to
use the new names.

Renaming makes names less informative. The method's calculations and execution paths are handled
by other transformers.

### Renamer example

```json
{
  "transformers": {
    "renamer": {
      "enabled": true,
      "renameOptions": ["PACKAGES", "CLASSES", "FIELDS", "METHODS"],
      "packageMode": "RENAME",
      "packageName": "protectedapp",
      "dumpMappings": true,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

This enables package, class, field, and method renaming. It also writes a mapping file.
If your application exposes names to another program or framework, add the required exclusions
before using this example.

### Choose what to rename

`renameOptions` is an array of these exact names. You can select several:

| Value | What it changes |
| --- | --- |
| `PACKAGES` | The package path, such as `com.example.accounts`. |
| `CLASSES` | Class names, such as `AccountManager`. |
| `FIELDS` | Field names, such as `balance`. |
| `METHODS` | Eligible method names, such as `calculateBalance`. |
| `LOCAL_VARIABLES` | Local-variable names in available debug metadata. |
| `PARAMETER_NAMES` | Existing method and constructor parameter names visible through Java reflection. |

`renameOptions` defaults to `[]`. With an empty list, no rename categories are selected, even
if `enabled` is `true`.

### Parameter names and reflection

`javac -parameters` stores parameter names in the `MethodParameters` attribute, even when
debug information is disabled. Select `PARAMETER_NAMES` to change those names. This option
leaves parameter types, order, flags, and annotations intact. It preserves unnamed and mandated
parameters. Synthetic parameters keep their names except for javac's captured variables
(`val$…`) when `FIELDS` also renames the corresponding field. A record's canonical constructor
continues to follow its component names.

Select both `PARAMETER_NAMES` and `LOCAL_VARIABLES` to use the same generated name for a
parameter and its matching debug entry. Each option alone changes only its own metadata.

**Check callers that rely on parameter names.** A framework that binds request fields or
constructor arguments using `Parameter.getName()` will see the new names. Exclude the affected
methods or constructors, or leave `PARAMETER_NAMES` off. Names stored in annotations are
preserved, so a reference to a parameter by name inside an annotation can also require an exclusion.

### Package and mapping settings

| Setting | Default | How to use it |
| --- | --- | --- |
| `packageMode` | `"RENAME"` | Choose how renamed packages are arranged. Applies when `PACKAGES` is selected. |
| `packageName` | `"qprotect"` | The base package used for package renaming. |
| `dumpMappings` | `false` | Set to `true` to save the original-to-generated names in a `.qmap` file beside the output. |

The three package modes are:

- `RENAME`: replace package segments while keeping the package depth.
- `FLATTEN`: arrange renamed packages under the base package without retaining their original depth.
- `RANDOMIZE`: generate randomized package depth.

The [dictionary settings](dictionaries.md) control the spelling and minimum length of generated
names. Changing `packageMode` does not select a different dictionary.

### Names that must stay readable to other code

Another plugin, an external API caller, a serializer, or a reflective lookup such as
`getMethod("calculateBalance")` may require a particular name. Keep those names through exclusions
instead of assuming every external lookup can be updated.

Use the class browser to preserve a whole class or select an individual method or field. A method
selection can preserve one overload while allowing a different overload to be renamed. Keeping
mappings also helps you identify renamed classes and methods when investigating a problem.

## String Encryption

**Use this to hide text written directly into your code.** Examples include messages, URLs, and
other string constants such as `"Connection accepted"`.

The protected file stores an encoded representation, and generated code obtains the original
text when the program needs it. The program should still display or use the same text. This
section operates on eligible constants in classfiles; it does not automatically encrypt separate
files such as images, JSON resources, or text downloaded from a server.

### String Encryption example

```json
{
  "transformers": {
    "strings": {
      "enabled": true,
      "aesEncryption": true,
      "polymorphicEncryption": false,
      "poolEncryption": false,
      "splitStrings": false,
      "polymorphicCount": 5,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

This selects AES string encryption. To also use enhanced encryption, change
`polymorphicEncryption` to `true`. AES and enhanced encryption can be selected together.

### String settings

| Setting | Default | What it does |
| --- | --- | --- |
| `aesEncryption` | `false` | Protects string constants using AES-GCM and generated runtime decoding. |
| `polymorphicEncryption` | `false` | Uses generated math-based decoder variants for eligible string constants. This is also called enhanced string encryption. |
| `poolEncryption` | `false` | Moves strings into generated pools and replaces their original loads with generated lookups. Pooling alone does not encrypt strings. The pooling pass is skipped while AES is enabled. |
| `splitStrings` | `false` | Requests more aggressive splitting of long strings in the non-AES pipeline. The pieces are joined at runtime. See the length rules below. |
| `polymorphicCount` | `5` | Maximum generated enhanced decoder variants per class and runtime key mode. |

A decoder variant is a different generated routine for recovering a string. Increasing
`polymorphicCount` allows more variants; it is not an encryption-key length or a guaranteed number
of encryption layers. The count is limited by the number of eligible strings. Leave it at `5`
unless you specifically want to change that limit.

AES and polymorphic encryption also protect executable interface methods in Java 9+
class files when targeting the JVM. Java 8 interface methods and Android interfaces are
left unchanged by these two passes.

### Splitting and pooling behavior

With AES enabled, the splitter and pooler leave eligible literals to AES. AES handles long values
without a plaintext reconstruction chain and can reuse the same encoded value for repeated literals.
Without AES, the splitter uses these thresholds:

| Selected settings | Minimum string length considered for splitting |
| --- | --- |
| AES disabled, `splitStrings: true` | 32 characters |
| AES disabled, `splitStrings: false` | 128 characters |

This is why short strings can remain unsplit, and why enabling the string section can still split
long text even when the more aggressive split setting is off. Pooling is a separate alternative
that is skipped when AES is selected. Setting every string switch to `true` does not cause every
pass to run on every string.

Generated decoders and lookups add code and runtime work. Check both startup and repeated uses
of frequently accessed strings when comparing configurations.

## Number Encryption

**Use this to make number constants and calculations less direct to read.** A plain `42` can be
replaced with operations that calculate `42` when the program runs. The value used by the program
stays the same.

There are three separate choices: protect individual constants, move integer constants into
pools, and rewrite arithmetic expressions. They can be selected independently.

### Number Encryption example

```json
{
  "transformers": {
    "numbers": {
      "enabled": true,
      "encryptNumbers": true,
      "poolNumbers": false,
      "arithmetic": true,
      "compactProtection": true,
      "maxNumberGrowthBytes": 256,
      "maxArithmeticGrowthBytes": 512,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

This selects direct constant protection and arithmetic rewriting, with per-method growth limits.

### Number settings

| Setting | Default | What it does |
| --- | --- | --- |
| `encryptNumbers` | `false` | Replaces eligible numeric constants with generated decoding expressions. |
| `poolNumbers` | `false` | Moves eligible integer constants into generated arrays and replaces their original loads with lookups. |
| `arithmetic` | `false` | Rewrites eligible calculations with equivalent combinations of arithmetic and bitwise operations. |
| `compactProtection` | `true` | Keeps direct number encryption, number pooling, and arithmetic rewriting focused on application code rather than generated helpers. Direct encryption and arithmetic use the growth budgets below. |
| `maxNumberGrowthBytes` | `256` | Maximum added bytecode bytes per method for direct number encryption in compact mode. |
| `maxArithmeticGrowthBytes` | `512` | Maximum added bytecode bytes per method for arithmetic rewriting in compact mode. |

The growth settings count bytes of generated code. They are not limits on the numbers your
program can use, and they are not limits on the entire JAR's size.

### Understand the budgets

With `compactProtection: true`, a budget of `0` or a negative value disables its corresponding
pass. For example, `maxNumberGrowthBytes: 0` disables direct number encryption in compact mode;
it does not mean unlimited growth.

With `compactProtection: false`, those two per-method budgets do not apply. More generated code
can mean a larger output and more runtime work. The general JVM method-size limits still apply.
Number pooling also skips methods selected for native virtualization to avoid expanding constants
into extra Java operations before those methods become VM code.

## Reference Encryption

**Use this to make method calls and field accesses harder to identify directly in compiled code.**
A reference is the information identifying the target of a call or field access. For example,
`account.getBalance()` names a method, and `account.balance` names a field.

qProtect can replace eligible direct references with generated call sites that resolve the actual
target at runtime. A call site is the place in the code where a call happens. The first use
resolves the protected target; later uses reuse the linked target instead of repeating all of
the initial resolution work.

### Reference Encryption example

```json
{
  "transformers": {
    "references": {
      "enabled": true,
      "referenceOptions": ["METHOD_REFERENCES", "FIELD_REFERENCES"],
      "maximumJunkArguments": 3,
      "maximumStringLength": 6,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

This selects both method and field reference protection.

### Reference settings

| Setting | Default | What it does |
| --- | --- | --- |
| `referenceOptions` | `[]` | Selects which kinds of reference to protect. |
| `maximumJunkArguments` | `3` | Number of unused metadata entries added to call sites that do not use a per-method runtime salt. Zero omits this padding. |
| `maximumStringLength` | `6` | Length of the generated junk strings used for that metadata padding. |

Choose one or both entries in `referenceOptions`:

- `METHOD_REFERENCES`: method calls.
- `FIELD_REFERENCES`: field reads and writes.

An empty list selects neither kind. The two padding settings change generated metadata; they do
not change your methods' real parameters. A salt is a runtime key value used by qProtect; sites
that already use one do not need this padding. Keep the padding defaults if you do not need to
tune that metadata.

The generated call sites require Java 8 or newer classfiles. Some references are deliberately
left direct when rewriting them would be unsafe.

## Call Graph Flattening

**Use this to make the routes between your methods harder to follow.** A call graph describes
which methods call which other methods.

A direct call can become a call through a generated dispatcher. The dispatcher is a helper that
chooses and invokes the intended target:

```text
Original:   caller -> target method
Protected:  caller -> generated dispatcher -> target method
```

qProtect generates dispatchers per package for eligible method calls and can route eligible
field accesses through generated accessor methods. An accessor is a helper that reads or writes
the field on the original class.

### Call Graph Flattening example

```json
{
  "transformers": {
    "callGraphFlattening": {
      "enabled": true,
      "exclusions": ["**"],
      "inclusions": ["com.example.internal.**"]
    }
  }
}
```

This example protects only `com.example.internal` and its subpackages. Replace that pattern with
your own package. For all otherwise eligible input code, use empty arrays for both scope lists
and review your global exclusions.

There are no additional tuning switches in this section. It has its own enable switch and scope,
and runs before Reference Encryption. You can use either transformer independently or both in
the same project.

### Performance and coverage

Call routing can require temporary argument arrays, converting primitive values into objects,
and additional helper calls. Converting a primitive such as `int` into its object wrapper is
called boxing. This extra work matters most for methods called frequently.

This transformer is experimental. Constructors, interface-related calls, and other unsupported
or unsafe targets are not all rewritten. An enabled transformer is not a promise that every
call in the input will go through a dispatcher.

## Control Flow

**Use this to make the steps inside a method harder to reconstruct.** Control flow is the order
in which a method executes instructions: branches, loops, jumps, and exception paths.

For example, a simple `if/else` has two easy-to-follow paths. Flow protection can split those
paths into blocks, rearrange them, and introduce a dispatcher that determines which block runs
next. The method should still calculate the same result.

Control Flow operates inside methods. Call Graph Flattening changes how calls are routed between
methods. Both protections have independent sections.

### Control Flow example

```json
{
  "transformers": {
    "flow": {
      "enabled": true,
      "flattening": true,
      "costAwareDispatch": true,
      "replaceSystemExit": false,
      "variableTransformer": false,
      "blockSplitter": false,
      "enhancedGoto": false,
      "exceptionRange": false,
      "conditionMutator": true,
      "lvtScrambler": false,
      "exceptionBouncer": false,
      "exclusions": ["**"],
      "inclusions": ["com.example.internal.**"]
    }
  }
}
```

This selects flattening and condition mutation for one package tree. Replace the package pattern
with your own. The false switches show other available passes; you can omit them to use their
default values.

### Control Flow settings

| Setting | Default | What it changes |
| --- | --- | --- |
| `flattening` | `false` | Routes eligible blocks of a method through a dispatcher-driven state machine. |
| `costAwareDispatch` | `true` | Uses compact dispatcher forms and focuses extra state aliases on joins and loops. This tunes flattening; it does not enable flattening by itself. |
| `blockSplitter` | `false` | Splits and relocates blocks of instructions to obscure their original order. |
| `enhancedGoto` | `false` | Replaces simple jumps with more involved forward/backward jump structures. |
| `conditionMutator` | `false` | Rewrites branch tests into equivalent expressions. |
| `variableTransformer` | `false` | Stores eligible local values in an `Object[]` array and rewrites accesses to them. |
| `lvtScrambler` | `false` | Masks eligible integer locals when stored and unmasks them when read. |
| `exceptionRange` | `false` | Applies experimental changes to exception-handler ranges. |
| `replaceSystemExit` | `false` | Replaces eligible direct `System.exit(int)` calls with an indirect exit sequence. |
| `exceptionBouncer` | `false` | Reserved setting. No exception-bouncer pass is currently active. |

A block is a group of instructions handled as part of an execution path. A dispatcher chooses
which block should execute next. The "state" in a state machine is the value tracking that choice.

### Interactions to know

- `costAwareDispatch` affects flattening. Leaving it `true` while `flattening` is `false` does not turn on a separate protection pass.
- `lvtScrambler` is skipped for a method when `variableTransformer` is enabled for that method.
- `replaceSystemExit` still exits the process when the protected call executes. It changes how the call is made.
- `exceptionRange` changes exception-handling structure, so exercise code paths that throw and catch exceptions when using it.
- `exceptionBouncer` currently adds no protection.

Combining passes can add branches, calculations, storage operations, and code size. Measure the
parts of your application that run frequently instead of assuming that selecting more switches
has no cost.

Flow supports [`@TransformerOptions` on classes, methods, and constructors](annotations.md#override-control-flow-options). The parent Flow section
must remain enabled, and normal exclusion rules still apply. You can also choose methods directly
in the class browser without writing Java annotations.

## Method Inliner

**Use this to copy eligible method bodies into the places that call them.** If several parts of
your program call a small helper, a reader can normally inspect that helper once to understand
what all those calls do. Inlining can place copies of its instructions into the callers.

```text
Original:   caller calls helper(); helper performs the calculation
Protected:  caller contains a copy of the helper's calculation
```

The copied instructions become part of the caller and can be processed by later protections.
Copying code into several callers can also increase output size. This transformer is experimental.

### Method Inliner example

```json
{
  "transformers": {
    "inliner": {
      "enabled": true,
      "maxPasses": 2,
      "maxInlineInstructions": 100,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

### Inliner settings

| Setting | Default | What it means |
| --- | --- | --- |
| `maxPasses` | `2` | How many inlining rounds to perform. A later round can inline calls exposed by an earlier round. |
| `maxInlineInstructions` | `100` | Maximum instruction count of a method body considered as an inlining candidate. |

An instruction is a compiled bytecode operation. `maxInlineInstructions` is not the number of
source-code lines or methods to inline.

Increasing `maxPasses` can duplicate more code; values above 3 are not recommended. Increasing
`maxInlineInstructions` allows larger candidate bodies, which can grow callers more quickly.
Methods that cannot safely be copied or do not fit the available space are skipped. Inlining is
not a guarantee of a smaller or faster program.

## Parameter Obfuscation

**Use this to change how values are passed into eligible methods.** Parameters are the inputs
to a method. For example, `quantity` and `product` are parameters of
`buy(int quantity, String product)`.

This transformer can collect the inputs into a single `Object[]` array. The caller creates the
array, and the called method reads its inputs back out. `Object[]` is an array that can hold
object values; primitive values such as integers must be wrapped as objects when needed.

Conceptually, the signature changes like this:

```text
Before: buy(int quantity, String product)
After:  buy(Object[] values)
```

This illustration shows the idea, rather than the exact generated names or complete bytecode.
The method still receives the original information and should perform the same operation.

### Parameter Obfuscation example

```json
{
  "transformers": {
    "parameterObfuscation": {
      "enabled": true,
      "exclusions": ["**"],
      "inclusions": ["com.example.internal.**"]
    }
  }
}
```

This selects the package `com.example.internal` and its subpackages. Replace that pattern with
your own package. There are no extra tuning switches beyond the common enable and scope settings.

### Compatibility and cost

Changing a method's parameter types also requires updating its callers. Related overriding
methods must change together so they continue to implement the same contract. qProtect skips
groups that cannot safely be rewritten, including externally constrained signatures.

Keep methods used through external APIs or name/type-based reflection in mind when setting the
scope. Selecting a method does not override the transformer's safety checks. Required call-site
updates may also affect callers outside the selected method scope.

Building arrays and wrapping/unwrapping values can add allocations and runtime work, especially
for methods called very frequently. This transformer is experimental.

## Return Value Obfuscation

**Use this to change how eligible methods give their results back to callers.** Normally, a
method such as `int calculateTotal()` returns the integer directly to the code that called it.

This transformer can change the method to store its result in generated per-thread storage.
The caller invokes the changed method and then reads the result from that storage.

```text
Original:   result = call method that returns an integer
Protected:  call changed method; read result from generated storage
```

Per-thread storage means that separate threads have their own result storage. The value is held
in memory while the program runs; this setting is not a database, file, or saved-result feature.

### Return Value Obfuscation example

```json
{
  "transformers": {
    "returnValueObfuscation": {
      "enabled": true,
      "exclusions": ["**"],
      "inclusions": ["com.example.internal.**"]
    }
  }
}
```

Replace the package pattern with your own. There are no extra tuning switches in this section.

### Compatibility and cost

Eligible related methods change together, and their callers are updated to read the result.
A method with no return value has no result to hide. Methods whose signatures must remain
compatible with external code can be skipped.

Reading and writing generated storage adds runtime work. Exercise frequently called methods and
any reflective callers when testing this protection. This transformer is experimental.

## Local Variable Transformer

**Use this to make temporary integer values inside a method less straightforward to follow.**
A local variable is a temporary value used while a method executes, such as a loop counter or
an intermediate calculation result.

The `locals` transformer can pack two 32-bit integer locals into one 64-bit `long` storage slot.
It rewrites their reads and writes so the program obtains the original values when needed.
The transformed code has to extract and update the packed parts instead of accessing the two
plain integer locals directly.

### Local Variable Transformer example

```json
{
  "transformers": {
    "locals": {
      "enabled": true,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

This section has no extra tuning switches. Methods without suitable integer locals may have
nothing for this transformer to change. The unpacking and updating operations can add runtime work.

### Which local-variable option do you want?

Several settings mention variables, but they perform different operations:

| Setting | Effect |
| --- | --- |
| `locals.enabled` | Packs eligible integer locals into shared long storage. |
| `flow.variableTransformer` | Rewrites eligible local values to use an `Object[]` array. |
| `flow.lvtScrambler` | Masks eligible integer locals on storage and unmasks them when read. |
| Renamer's `LOCAL_VARIABLES` | Changes local-variable names in available debug metadata. |
| Renamer's `PARAMETER_NAMES` | Changes parameter names read by Java reflection. |

Changing a debug name does not perform any of the storage transformations in the first three
rows. Removing local-variable debug tables with Debug Stripper can remove that name metadata
altogether.

## Access Mutator

**Use this to change eligible visibility flags in the compiled classes.** Visibility flags are
modifiers such as `private`, `protected`, and `public`.

The current Access Mutator widens eligible classes, fields, and static methods to `public`.
It preserves other flags such as `static` and `final` and skips delicate class/member kinds.
Ordinary instance-method visibility is kept to avoid creating invalid overriding relationships.

### Access Mutator example

```json
{
  "transformers": {
    "accessMutator": {
      "enabled": true,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

There are no additional tuning switches. This example allows eligible input classes and members
to have their access flags widened, subject to global exclusions.

### What this means for your program

A private field that becomes public is more accessible to other code. This option does not add
access restrictions or encrypt the field's contents. It changes access information that a reader
might otherwise use to infer the original program structure.

If external code inspects modifiers and requires particular values, exclude the relevant class
or member. An already-public or deliberately skipped member may produce no change in the count.

## Debug Stripper

**Use this to remove selected information that a compiler leaves for debugging and tooling.**
Classfiles can contain the original source filename, source line numbers, local-variable debug
names, and other metadata. A program can often execute without that information, but debuggers,
stack traces, or other tools may use it.

Choose exactly which categories you want to remove. The categories are independent.

### Debug Stripper example

```json
{
  "transformers": {
    "debugStripper": {
      "enabled": true,
      "stripOptions": ["SOURCE_DEBUG", "SOURCE_FILE", "LOCAL_VARIABLES"],
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

This removes source debug extensions, source filenames, and local-variable debug tables. It
keeps line-number tables because `LINE_NUMBERS` is not in the list.

### Debug categories

`stripOptions` defaults to `[]`. With no selected categories, enabling the section alone does
not choose what to remove.

| Value | What is removed | Practical effect |
| --- | --- | --- |
| `SOURCE_DEBUG` | Source debug extension data | Removes extra source-mapping information used by some compilers and debuggers. |
| `SOURCE_FILE` | Original source filename | Source filenames can disappear from tool output and stack traces. |
| `LINE_NUMBERS` | Mappings from instructions to source line numbers | Runtime stack traces lose source line-number detail. |
| `LOCAL_VARIABLES` | Local-variable debug tables | Debuggers and decompilers have less information about original local names and types. |
| `EXCEPTIONS` | Declared exception metadata, such as a method's `throws` list | Tools that inspect declared exceptions see less metadata. Actual try/catch instructions still exist. |
| `KOTLIN_METADATA` | Kotlin metadata annotations | Kotlin-aware tools can lose information they use to interpret the class. |

Removing metadata does not remove the instructions that perform your calculations. In particular,
`EXCEPTIONS` does not mean "disable exceptions" or "delete catch blocks." Leave the metadata
categories required by your debugger, framework, or runtime tools out of the list.

## Member Shuffler

**Use this to change the order in which methods and fields are listed inside a classfile.**
For example, declarations originally ordered as `first`, `second`, and `third` may be stored
in a different order in the protected file.

### Member Shuffler example

```json
{
  "transformers": {
    "shuffle": {
      "enabled": true,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

There are no additional tuning switches. Shuffling declaration order does not reorder the
instructions inside each method or rename the declarations. A viewer that sorts members by name
may therefore show little visible difference even though their stored order changed.

If code inspects declarations and relies on their order, keep those classes excluded.

## Annotation Encryption

For `@Include`, `@Exclude`, and `@TransformerOptions`, see [Java annotations](annotations.md).

**Use this to protect supported values attached to annotations that your own processed code reads.**
An annotation stores information on a class, method, or field. For example, an annotation might
store a label or a numeric option. The annotation type and its occurrences are different things:
the type declares the available fields, while an occurrence supplies the values on a target.

This transformer can encode string and primitive values, supported one-dimensional arrays, and
default values on public annotation types supplied in the input. Eligible readers in the processed
input are rewritten to obtain the original decoded values.

### Annotation Encryption example

```json
{
  "transformers": {
    "annotationEncryption": {
      "enabled": true,
      "exclusions": ["**"],
      "inclusions": ["com.example.internal.**"]
    }
  }
}
```

Replace the package pattern with the package containing the annotation types, occurrences, and
readers you intend to protect. Scope rules apply to the relevant annotation declarations, uses,
and readers; including one package does not automatically make outside readers eligible.

### Check who reads the annotations

Frameworks commonly read annotations to discover services, configure behavior, or register
classes. If those readers live outside your processed input, they can observe encoded values
because qProtect cannot rewrite their code.

Use this protection only for annotations whose relevant readers can be updated together. Keep
framework-owned or externally read annotations excluded. Ordinary String Encryption covers text
constants in method code; Annotation Encryption deals with stored annotation values.

## Type Obfuscation

**Use this to change how eligible constants are obtained from classfiles.** The current
implementation places eligible constants behind Java's `ConstantDynamic` mechanism: generated
code supplies the constant through a resolver instead of leaving the original direct load.

The application should still receive the same value. Class and package naming is controlled by
the Renamer; this section changes constant loading.

### Type Obfuscation example

```json
{
  "transformers": {
    "typeObfuscation": {
      "enabled": true,
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

There are no extra tuning switches. This transformer is experimental and needs Java 11 or newer
classfiles and runtime support. It skips older classfiles. Setting `runtime.java` to 11 or higher
does not upgrade classfiles that were compiled for Java 8.

If your protected application must run on Java 8, keep this transformer disabled. Check the Java
version of the actual output environment, rather than only the version launching qProtect.

## Native Virtualizer

For problems with local compilation, see [native build troubleshooting](../troubleshooting.md#output-and-native-builds).

**Use this to move eligible Java method bodies into code executed by a native virtual machine.**
Normally, a decompiler can inspect the JVM instructions of a Java method. With virtualization,
the method enters qProtect's generated runtime, which executes a protected instruction format
through a native VM. The generated native libraries are embedded into the protected output.

This changes the representation and execution of selected method bodies. It does not mean that
every class, method, or resource becomes native code.

### Native Virtualizer example

```json
{
  "transformers": {
    "virtualizer": {
      "enabled": true,
      "antiDebug": true,
      "classIntegrity": true,
      "platforms": ["WINDOWS_X86_64", "LINUX_X86_64"],
      "runnerClassName": "dev.mdma.qprotect.runtime.VM",
      "vmProtect": false,
      "vmProtectConPath": "",
      "exclusions": ["**"],
      "inclusions": ["com.example.internal.**"]
    }
  }
}
```

This targets the example package and builds native support for Windows and Linux on 64-bit
Intel/AMD processors. Replace the package and platform list with your own requirements.

### Virtualizer settings

| Setting | Default | What it means |
| --- | --- | --- |
| `antiDebug` | `true` | Detects native debuggers and blocks attachment where supported by the target platform. |
| `classIntegrity` | `true` | Checks protected classfiles for changes. Tools that rewrite those classes can conflict with the check. |
| `platforms` | All six desktop targets below | Selects the operating systems and CPU architectures supported by the generated native libraries. |
| `runnerClassName` | `"dev.mdma.qprotect.runtime.VM"` | Binary name of the generated Java VM runner class. An empty string requests a random name. |
| `vmProtect` | `false` | Runs VMProtect on the generated native libraries. Requires a valid VMProtect license and its console program. |
| `vmProtectConPath` | `""` | Path to that VMProtect console program. A Windows executable on Linux is launched through Wine. |

`runnerClassName` names a class qProtect generates. Use an unused name so it does not collide
with a class already present in your input. `vmProtect` is a separate optional processing step;
normal native virtualization does not require you to enable it.

If other software deliberately rewrites your protected classfiles, such as through instrumentation,
evaluate `classIntegrity` for that setup. Turning it off disables the classfile integrity check;
test the resulting output through your actual loader.

### Choose the platforms your users will run

The platform list describes the machines running the protected program, not just the machine
building it. All listed targets are 64-bit. Match both the operating system and CPU architecture.

| Platform | Intended runtime environment |
| --- | --- |
| `LINUX_X86_64` | Linux on Intel/AMD x86-64. |
| `LINUX_AARCH64` | Linux on ARM64. |
| `WINDOWS_X86_64` | Windows on Intel/AMD x86-64. |
| `WINDOWS_AARCH64` | Windows on ARM64. |
| `MACOS_X86_64` | macOS on Intel. |
| `MACOS_AARCH64` | macOS on Apple Silicon. |
| `ANDROID_X86_64` | Android on x86-64, commonly emulators. |
| `ANDROID_AARCH64` | Android on ARM64, commonly physical devices. |

The bundled configuration selects the six desktop targets, excluding the two Android targets.
Select desktop targets for JAR output and Android targets for APK output. Selecting more targets
builds more native libraries; it does not make one native library compatible with every platform.

### Build time and runtime cost

Native compilation adds build work, and VM execution can add runtime overhead. Start by selecting
the methods or package you need, then measure startup and the relevant workloads on your actual
platforms. A method called thousands of times per second can have a different cost from a method
called once during initialization.

## Packer

The Packer requires a single input. For an executable JAR, check the `Main-Class` entry
in the manifest. For a plugin or mod, keep its loader metadata and add the matching
platform API to `libraries`.

**Use this to change how application classes are stored and loaded from the output archive.**
The Packer puts eligible classes into an encrypted payload inside the archive and generates a
bootstrap that loads them. A bootstrap is the small startup component that runs before the
protected application and prepares its classes for execution.

A tool opening the archive can encounter the encrypted payload instead of finding every packed
class as an ordinary classfile entry. The output still needs its bootstrap and any classes that
must remain directly visible to the application's framework or class loader.

### Packer example

```json
{
  "transformers": {
    "packer": {
      "enabled": true,
      "payloadName": ".PROTECTED",
      "entryPoint": "",
      "exclusions": [],
      "inclusions": []
    }
  }
}
```

The empty `entryPoint` uses automatic detection. Keep it empty unless your application needs an
explicit framework entrypoint override.

### Packer settings

| Setting | Default | What it means |
| --- | --- | --- |
| `payloadName` | `".PROTECTED"` | Name of the resource inside the output archive that holds the encrypted payload. It is not a path to a separate output JAR. |
| `entryPoint` | `""` | Optional framework entrypoint override. Empty asks qProtect to detect it. |

Automatic detection covers Java agents, Fabric/Meteor, Bukkit/Paper, BungeeCord, Velocity, and
Forge/NeoForge entrypoints. Required startup and framework classes are handled so their original
loaders can still find them. Exclude additional classes that your environment must access directly.

This transformer is experimental. Packing changes class loading and startup, so test the output
with the same launcher, framework, and deployment arrangement your users run. The encryption,
bootstrap, and loading work can affect startup and archive size.

## Check that your choices do what you expect

An enabled transformer only changes eligible code. A count of zero can be normal if its selected
code contains no matching instructions, has the wrong classfile version, is excluded, or cannot
safely support that transformation. Some passes also skip work already handled by another pass.

When reviewing a configuration:

1. Confirm you are running the edited project, and check its input and output paths.
2. Check the section's `enabled` switch and any individual options or category lists.
3. Check global and transformer-specific exclusions. Replace example package patterns with your own.
4. Check the specific interactions described above, such as AES skipping the string-pooling pass.
5. Run the protected output and exercise the features affected by the newly selected transformer.

Use `reportTransformerSizes: true` at the project root when comparing how protections affect
class size. Use the same inputs and an explicit `seed` when you want to compare random choices
consistently. Test changes one transformer at a time so a new compatibility or performance issue
can be traced to a specific configuration change.
