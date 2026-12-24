# Exclusions and inclusions

[Configuration](README.md) · [Annotation patterns](#annotation-patterns) · [Rule precedence](#rule-precedence)

When a rule appears to have no effect, check the original class name, the member descriptor
and the scope of the rule. A matching transformer rule can override a global rule. Test one
class first and check the output against the API or framework that loads it.

Scope rules control which classes and members a transformer may process. Global rules live at
the project root. Each transformer has its own `exclusions` and `inclusions` arrays.

An exclusion skips a matching target. An inclusion can override an exclusion. **An inclusion
list alone does not restrict processing to that list:** targets with no matching rule remain
eligible. To process only selected targets, exclude `"**"` and include the desired targets.

## Use the class browser

Set your project inputs, then open **Project > Exclusions** to browse their classes. Expand
packages and classes to reach methods and fields. Use the Exclusions and Inclusions views to
edit the corresponding rules. A mixed state means that only part of a package or class is
selected.

Each transformer's class browser also shows inherited global rules. A transformer-specific
inclusion can re-enable a class or member excluded globally. Advanced patterns let you enter
wildcards or annotation expressions directly. Reload classes after changing an input archive.

Selections are saved as patterns in the JSON file. Method selections include their full JVM
descriptor, so overloads can be selected independently.

## Pattern syntax

| Pattern | Matches |
| --- | --- |
| `com.example.Service` | That class and its inner classes. |
| `com.example.*` | Classes directly in that package. |
| `com.example.**` | Classes in that package and all subpackages. |
| `**` | All classes. |
| `com/example/Service#start()V` | One zero-argument method returning `void`. |
| `com/example/Service#run(Ljava/lang/String;)I` | The overload accepting a string and returning an integer. |
| `com/example/Service#value:J` | The `long` field named `value`. |
| `com/example/**#run*` | Matching method/member selector text in that package tree. |
| `@com.example.Keep` | Classes or members directly carrying that annotation. |

Class owners accept dotted or slash-separated names. JVM descriptors use slashes inside
reference types. Exact method selectors do not automatically select methods in inner classes.
Matching uses original names and descriptors through renaming and signature changes.
Constructors use `<init>` and static initializers use `<clinit>`.

| Descriptor | Type |
| --- | --- |
| `I` | `int` |
| `J` | `long` |
| `Z` | `boolean` |
| `V` | `void`, for method return types |
| `Ljava/lang/String;` | `java.lang.String` |
| `[I` | `int[]` |
| `[Ljava/lang/String;` | `String[]` |

## Global exclusions with a transformer override

This skips the `com.example.api` package globally, then allows one of its methods to receive
flow protection:

```json
{
  "exclusions": ["com.example.api.**"],
  "inclusions": [],
  "transformers": {
    "flow": {
      "enabled": true,
      "flattening": true,
      "exclusions": [],
      "inclusions": ["com/example/api/Service#calculate(I)I"]
    }
  }
}
```

The override does not enable sibling methods or other transformers for that excluded package.

## Process only selected code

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

This limits call graph flattening to the selected package tree. Other transformers keep their
own scopes. Call graph flattening has an independent section and enable switch.

## Annotation patterns

To mark targets in Java source with `@Include` or `@Exclude`, see
[Java annotations](annotations.md). The patterns below let you use annotations that
are already present in your application.

Prefix an annotation type with `@` to match directly annotated classes or members. Patterns such
as `@com.example.*`, `@com.example.**`, and `@**` are supported. An annotation must be retained
in bytecode with `CLASS` or `RUNTIME` retention. Source-only annotations cannot match.

```json
{
  "transformers": {
    "renamer": {
      "enabled": true,
      "renameOptions": ["METHODS", "FIELDS"],
      "exclusions": ["@com.example.Keep"],
      "inclusions": []
    }
  }
}
```

This selects annotated occurrences, not the annotation declaration itself. If an external tool
also needs the annotation type's original name, exclude that class from renaming separately.
Matching does not inspect inherited annotations, meta-annotations, or annotation arguments.

## Rule precedence

1. [Explicit qProtect annotations](annotations.md#which-rule-wins) take precedence over configured patterns.
2. Matching transformer-specific rules override global rules.
3. Within a scope, a matching member selector or member annotation takes precedence over class rules.
4. Within the same target and scope, the more specific rule wins. An equally specific inclusion wins a tie.
5. A target with no matching rule is eligible.

Scope rules select targets for an already enabled transformer. They do not enable disabled
transformers or individual options. Class-wide operations such as class renaming and packing
cannot be divided into independent method operations; required call-site rewrites can still
update callers of a transformed method.
