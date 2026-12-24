# Control obfuscation with Java annotations

[Configuration](README.md) · [Rule precedence](#which-rule-wins) · [Transformer IDs](#transformer-ids-and-categories) · [Flow options](#override-control-flow-options)

Use annotations to keep protection rules beside the Java code they affect. For example, you can
preserve the name of a field read by a serializer, virtualize one method in a class, or turn off
control flow flattening in a frequently called method.

| Goal | Use | Where |
| --- | --- | --- |
| Skip a protection | `@Exclude` | Class, method, constructor, or field |
| Make a target eligible again | `@Include` | Class, method, constructor, or field |
| Change individual Control Flow options | `@TransformerOptions` | Class, method, or constructor |

**Enable the transformer in your project first.** An annotation selects eligible code or
overrides supported options. It cannot turn on a disabled transformer.

Already using a marker such as `@com.example.Keep`? Match it in your
[project rules](exclusions.md#annotation-patterns) without adding a dependency.
To protect values stored in your own annotations, see
[Annotation Encryption](transformers.md#annotation-encryption).

## Add the compile-time dependency

The published [qprotect-api JAR](https://nexus.qtechnologies.dev/repository/maven-public/dev/mdma/qprotect/qprotect-api/2.0.0/qprotect-api-2.0.0.jar) includes the annotations. Use JDK 21 to compile these
examples. Your application's target Java version is a separate setting.

### Maven

Add the following repository and dependency to your `pom.xml`. If you already have
`repositories` or `dependencies` sections, add the entries to those sections.

```xml
<repositories>
    <repository>
        <id>qtechnologies-public</id>
        <url>https://nexus.qtechnologies.dev/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>dev.mdma.qprotect</groupId>
        <artifactId>qprotect-api</artifactId>
        <version>2.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

### Gradle Kotlin DSL

Add the repository and dependency to your Java project's `build.gradle.kts`.

```kotlin
repositories {
    maven { url = uri("https://nexus.qtechnologies.dev/repository/maven-public/") }
}

dependencies {
    compileOnly("dev.mdma.qprotect:qprotect-api:2.0.0")
}
```

The annotations have `CLASS` retention. Keep them in the compiled input until qProtect runs.
qProtect reads them from bytecode and removes its control annotations from the output.
You can leave the API JAR out of your application at runtime.

## Protect one method and keep a field name

Suppose your project enables the [Native Virtualizer](transformers.md#native-virtualizer)
and [Renamer](transformers.md#renamer), with field renaming selected. You want only
`calculateTotal` in this class to be eligible for virtualization. A serializer also needs
to find the field named `currency`.

```java
import dev.mdma.qprotect.annotations.Exclude;
import dev.mdma.qprotect.annotations.Include;
import dev.mdma.qprotect.annotations.TransformerIds;

@Exclude(transformers = TransformerIds.VIRTUALIZER)
class Invoice {
    @Exclude(transformers = TransformerIds.RENAMER)
    public String currency;

    @Include(transformers = TransformerIds.VIRTUALIZER)
    int calculateTotal(int subtotal, int discount) {
        return Math.max(0, subtotal - discount);
    }

    String displayCurrency() {
        return currency;
    }
}
```

The method-level `@Include` overrides the class exclusion for `calculateTotal` only.
`displayCurrency` stays outside the virtualizer. The field keeps its name, and the renamer
can still process eligible methods. An `@Include` on its own would leave the other methods
eligible too.

## Select multiple protections

Use `transformers` for individual [IDs](#transformer-ids-and-categories) and `types` for
categories. When you supply both, a match in **either** list is enough.

```java
import dev.mdma.qprotect.annotations.Exclude;
import dev.mdma.qprotect.annotations.ObfuscationTypes;
import dev.mdma.qprotect.annotations.TransformerIds;

class Messages {
    @Exclude(
        types = ObfuscationTypes.STRING_OBFUSCATION,
        transformers = {TransformerIds.STRING_POOLER, TransformerIds.FLOW})
    String status() {
        return "Ready";
    }
}
```

This excludes AES encryption, polymorphic string encryption, and string splitting through
the category. The two IDs also exclude string pooling and control flow for this method.

- A bare `@Exclude` or `@Include` applies to every transformer that checks the target.
- Explicit empty lists select nothing. `ObfuscationTypes.NONE` selects no category.
- Put class-wide rules, such as excluding a class from packing, on the class itself.

## Override Control Flow options

To flatten just one method, merge this fragment into your project. Keep the parent
`flow` section enabled and turn off flattening by default.

```json
{
  "transformers": {
    "flow": {
      "enabled": true,
      "flattening": false
    }
  }
}
```

```java
import dev.mdma.qprotect.annotations.TransformerIds;
import dev.mdma.qprotect.annotations.TransformerOptions;

class Shipping {
    @TransformerOptions(
        transformer = TransformerIds.FLOW,
        enable = "flattening",
        disable = "blockSplitter")
    int fee(int weight) {
        if (weight <= 0) return 0;
        return weight > 20 ? 15 : 5;
    }

    int estimate(int weight) {
        return weight * 2;
    }
}
```

`fee` requests flattening and skips block splitting. `estimate` inherits the project settings.
An option on a method or constructor takes priority over the same option on its class.
Unspecified options inherit from the class, then the project.

Control Flow is the built-in transformer that supports these overrides. Use the exact
keys below. For details on each pass, see [Control Flow](transformers.md#control-flow).

| Option key | Effect |
| --- | --- |
| `flattening` | Route blocks through a state machine. |
| `costAwareDispatch` | Tune dispatcher size when flattening is enabled. |
| `blockSplitter` | Split and relocate instruction blocks. |
| `enhancedGoto` | Rewrite jumps. |
| `conditionMutator` | Rewrite branch conditions. |
| `variableTransformer` | Store local values in an object array. |
| `lvtScrambler` | Mask integer locals when `variableTransformer` is off. |
| `exceptionRange` | Change exception-handler ranges (experimental). |
| `replaceSystemExit` | Replace direct calls to `System.exit(int)`. |

Unknown flow keys and conflicting values at the same scope cause an error. You can
enable a setting on a class and disable it on a method. You cannot override `enabled`,
selection rules, or numeric limits with `@TransformerOptions`.

## Which rule wins?

For each transformer, qProtect checks matching rules in this order.

1. `@Include` or `@Exclude` on the method, constructor, or field.
2. `@Include` or `@Exclude` on its class.
3. [Transformer-specific and global project rules](exclusions.md#rule-precedence).

If both annotations match at the same level, `@Include` wins. Without a matching rule,
the target is eligible. A member inclusion lets qProtect consider its enclosing class
without changing the rules for other members. Option overrides only apply to eligible targets.

Eligibility still depends on the operation. For example, the JVM requires constructors to
keep their special name, and a method in an inheritance hierarchy may need to keep its name
for compatibility. Other enabled transformers can still change the same code.

## Transformer IDs and categories

Use a `TransformerIds` constant or its exact, case-sensitive string value.
For example, `@Exclude(transformers = "string.aes")` and
`@Exclude(transformers = TransformerIds.AES_STRING_ENCRYPTION)` are equivalent.
The 17 [configuration sections](transformers.md#find-a-transformer) include several
individually selectable passes. A JSON section name such as `references` can differ
from the annotation ID `reference`.

| `TransformerIds` constant | String ID | `ObfuscationTypes` category |
| --- | --- | --- |
| `AES_STRING_ENCRYPTION` | `string.aes` | `STRING_OBFUSCATION` |
| `POLYMORPHIC_STRING_ENCRYPTION` | `string.polymorphic` | `STRING_OBFUSCATION` |
| `STRING_SPLITTER` | `string.splitter` | `STRING_OBFUSCATION` |
| `STRING_POOLER` | `string.pooler` | `STRING_POOLER` |
| `NUMBER_ENCRYPTION` | `number.encryption` | `NUMBER_OBFUSCATION` |
| `NUMBER_POOLER` | `number.pooler` | `NUMBER_POOLER` |
| `MBA` | `arithmetic.mba` | `ARITHMETIC_OBFUSCATION` |
| `TYPE_OBFUSCATION` | `type` | - |
| `FLOW` | `flow` | `FLOW_OBFUSCATION` |
| `REFERENCE_ENCRYPTION` | `reference` | `REFERENCE_OBFUSCATION` |
| `RENAMER` | `renamer` | `NAME_OBFUSCATION` |
| `ACCESS` | `access` | `ACCESS_OBFUSCATION` |
| `METHOD_INLINER` | `methodInliner` | `METHOD_INLINER` |
| `PARAMETERS` | `parameters` | `PARAMETER_OBFUSCATION` |
| `RETURN_VALUES` | `returnValues` | `RETURN_OBFUSCATION` |
| `CALL_GRAPH_FLATTENING` | `callGraphFlattening` | `CALL_GRAPH_FLATTENING` |
| `VIRTUALIZER` | `virtualizer` | `VIRTUALIZER` |
| `DEBUG_STRIPPER` | `debugStripper` | `DEBUG_STRIPPING` |
| `SHUFFLE_MEMBERS` | `shuffleMembers` | `SHUFFLE_MEMBERS` |
| `LOCALS` | `locals` | - |
| `PACKER` | `packer` | - |
| `ANNOTATION_ENCRYPTION` | `annotation` | `ANNOTATION_OBFUSCATION` |

A dash means you should use the transformer ID. For a [custom transformer](custom-transformers.md),
use the stable ID supplied by its author.

## If an annotation has no effect

- Check that the transformer and the desired operation are enabled. For example, enable
  field renaming before testing a renamer exclusion on a field.
- Check spelling and capitalization. qProtect silently ignores unknown selector IDs.
  Using constants lets the compiler catch typos.
- Inspect the input class with `javap -v -classpath input.jar com.example.Invoice`,
  replacing the path and class name. Look for the qProtect annotations under
  `RuntimeInvisibleAnnotations`. If they are missing, check earlier build steps for
  annotation stripping.
