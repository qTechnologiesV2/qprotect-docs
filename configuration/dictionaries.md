# Dictionaries

[Configuration](README.md) · [Project settings](project-settings.md) · [Renamer](transformers.md#renamer)

The dictionary settings are top-level project keys. For example, this fragment resets a
project to the two built-in defaults without changing the selected rename categories.

```json
{
  "dictionary": "lowercase",
  "minimumDictionaryLength": 1
}
```

Dictionaries provide the tokens used for generated class and member names. They affect the
spelling of generated names; select rename categories separately in `transformers.renamer`.

## Available presets

| `dictionary` | Tokens | Preset minimum length |
| --- | --- | --- |
| `qprotect` | Original qProtect word list | 1 |
| `lowercase` | `a-z` | `1` |
| `uppercase` | `A-Z` | `1` |
| `mixed` | `a-z`, `A-Z` | `1` |
| `numbers` | `0-9` | `10` |
| `alphanumeric` | `a-z`, `A-Z`, `0-9` | `1` |
| `lookalike_il` | `I`, `l`, `i` | `10` |
| `lookalike_oO` | `o`, `O`, `0` | `10` |
| `custom` | Tokens from a UTF-8 text file | `1` |

The bundled configuration selects `lowercase` and explicitly sets
`minimumDictionaryLength` to `1`.

## Minimum name length

```json
{
  "dictionary": "lookalike_il",
  "minimumDictionaryLength": 0
}
```

Zero uses the selected preset's minimum. A positive value overrides that minimum. Length is
measured in Java string characters; names can grow longer to avoid collisions or accommodate
whole dictionary tokens. The example uses the lookalike preset's minimum of 10 characters.

## Custom dictionaries

Create a UTF-8 text file with one token per line:

```text
alpha
beta
gamma
```

Then configure its path:

```json
{
  "dictionary": "custom",
  "customDictionaryPath": "dictionary.txt",
  "minimumDictionaryLength": 4
}
```

qProtect combines tokens to generate more names, so the file does not need a separate entry for
every class or member. Tokens are read in file order. Blank lines are ignored, surrounding
whitespace is trimmed, and duplicate tokens are removed.

Tokens cannot contain `.`, `;`, `[`, `/`, `<`, or `>`. Missing, unreadable, empty, or invalid
custom dictionary files stop setup with an error. Numeric generated names are valid JVM
bytecode names even though they are not ordinary Java source identifiers.

See [Renamer settings](transformers.md#renamer) to choose which name categories are changed.
