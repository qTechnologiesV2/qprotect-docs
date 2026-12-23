package dev.qtechnologies.example;

import static java.nio.charset.StandardCharsets.UTF_8;

import dev.mdma.qprotect.annotations.ObfuscationTypes;
import dev.mdma.qprotect.api.extension.ExtensionContext;
import dev.mdma.qprotect.api.jar.IJarFile;
import dev.mdma.qprotect.api.transformer.AbstractClassTransformer;
import dev.mdma.qprotect.api.transformer.TransformerScope;
import dev.mdma.qprotect.api.transformer.annotation.TransformerInfo;
import dev.mdma.qprotect.api.transformer.meta.ReleaseType;
import dev.mdma.qprotect.property.annotation.PropertyContainer;
import dev.mdma.qprotect.property.annotation.PropertyDefinition;
import java.util.Base64;
import java.util.Set;
import org.objectweb.asm.commons.CodeSizeEvaluator;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

/**
 * Replaces string literals with Base64 and emits a decoder at each load site.
 *
 * <p>{@link TransformerInfo} gives the engine the transformer ID, category and completion message.
 * {@link PropertyContainer} groups the settings below. Its ID is the literal key
 * {@code "example.base64"} inside the project's {@code customConfiguration} object.
 *
 * <p>Each {@link PropertyDefinition} describes one setting. The desktop reads these annotations to
 * build the panel. When a job starts, qProtect takes the declared defaults, applies the project's
 * overrides and writes the resulting values into the fields after construction.
 *
 * <p>To add an option, annotate an instance field and read it where the behavior changes.
 * By default, {@code type = AUTO} infers the control from the Java type. A concrete enum gives
 * you a dropdown and a set of that enum gives you a multi-select. Use {@code hidden = true} for a
 * setting that should load from JSON without appearing in the panel.
 *
 * @see PropertyDefinition
 * @see Base64Addon#register
 */
@TransformerInfo(
    id = "example.base64",
    name = "Base64 Strings",
    type = ObfuscationTypes.STRING_OBFUSCATION,
    releaseType = ReleaseType.STABLE,
    completionMessage = "Encoded {count} string literals with Base64.")
@PropertyContainer(
    id = "example.base64",
    name = "Base64 Strings",
    description =
        "Encode string literals and decode them at runtime with Java 8+. Base64 is reversible.")
public final class Base64Strings extends AbstractClassTransformer {
  // Code length, max_stack and CONSTANT_Utf8 length each fit in 65535.
  private static final int JVM_LIMIT = 65535;
  private static final int EXTRA_STACK = 3;
  private static final int EXTRA_CODE = 19; // Six 3-byte instructions and DUP around the LDC.

  /**
   * The desktop gives a boolean named {@code enabled} the main toggle. New projects start with
   * it off. The sample project saves {@code "enabled": true} to turn it on.
   *
   * <p>The pipeline asks {@link #isEnabled()} whether to run this transformer. That method must
   * return the setting for the switch to take effect.
   */
  @PropertyDefinition(defaultValue = "false")
  private boolean enabled;

  /**
   * Shortest literal to encode, measured by {@link String#length()} before UTF-8 conversion.
   *
   * <p>Follow this setting from the project file to {@link #encodeLiterals(MethodNode)}.
   *
   * <ul>
   *   <li>With no explicit {@code key}, the field name becomes the JSON key {@code minimumLength}.
   *       If you rename the field, keep {@code key = "minimumLength"} to read existing projects.
   *   <li>{@code name} labels the control and {@code description} supplies the hint below it.
   *       Changing either leaves the saved key alone.
   *   <li>The field is an {@code int}, so qProtect creates a number spinner and parses the
   *       annotation's text default {@code "1"} as the integer {@code 1}.
   *   <li>{@code minimum} and {@code maximum} are inclusive. Loading {@code 0} gives this field
   *       the value {@code 1}. The upper bound is {@code 65535}.
   *   <li>{@code order} sorts the settings in the panel. It has no effect on execution order.
   * </ul>
   *
   * <p>Try {@code "minimumLength": 15}. Both strings in {@code SampleApp.status()} stay plain,
   * while the longer greeting still gets encoded.
   */
  @PropertyDefinition(
      name = "Minimum length",
      description = "Leave shorter strings unchanged.",
      defaultValue = "1",
      minimum = 1,
      maximum = JVM_LIMIT,
      order = 1)
  private int minimumLength;

  /**
   * The desktop recognizes the keys {@code exclusions} and {@code inclusions} on string sets and
   * shows a single class browser. Each set defaults to empty and saves as a JSON array.
   *
   * <p>The rule {@code SampleApp#plain()Ljava/lang/String;} uses a JVM descriptor to select the
   * no-argument overload of {@code plain()} that returns a {@code String}.
   */
  @PropertyDefinition(order = 2)
  private Set<String> exclusions;

  /**
   * Local exceptions to broader rules. For example, exclude {@code SampleApp} in the project
   * and include {@code SampleApp#greeting()Ljava/lang/String;} here to process just that method.
   */
  @PropertyDefinition(order = 3)
  private Set<String> inclusions;

  // Derived once per job. Without @PropertyDefinition this stays out of the GUI and JSON.
  private TransformerScope scope;

  /** The registry supplies the job context. Read the bound settings in the lifecycle hooks below. */
  public Base64Strings(ExtensionContext context) {
    super(context);
  }

  @Override
  public boolean isEnabled() {
    return enabled;
  }

  @Override
  public boolean doInitialization(IJarFile jar) {
    super.doInitialization(jar);
    // Use the same rule matcher as the browser. It also knows the global rules and annotations.
    scope = context().scope(getMeta(), exclusions, inclusions);
    return false;
  }

  /** qProtect calls this before visiting a class. A single included method can let it through. */
  @Override
  public boolean isExcluded(ClassNode owner) {
    return scope.isExcluded(owner);
  }

  @Override
  protected boolean transformClass(IJarFile jar, ClassNode owner) {
    boolean changed = false;
    for (MethodNode method : owner.methods) {
      // Check each method so an inclusion for greeting() never pulls in its siblings.
      if (scope.isExcluded(owner, method)) continue;
      if (encodeLiterals(method)) changed = true;
    }
    return changed;
  }

  /** Only rewrite actual string loads. An LDC can also load numbers, class literals or handles. */
  private boolean encodeLiterals(MethodNode method) {
    if (method.maxStack > JVM_LIMIT - EXTRA_STACK) return false;
    int remaining = -1;
    boolean changed = false;

    // Iterate the original instructions so the new Base64 literals aren't encoded a second time.
    for (var instruction : method.instructions.toArray()) {
      if (!(instruction instanceof LdcInsnNode ldc)
          || !(ldc.cst instanceof String text)
          || text.length() < minimumLength) continue;

      byte[] bytes = text.getBytes(UTF_8);
      // Base64 emits four ASCII bytes per group, including padding. UTF-8 would also
      // silently replace any unpaired surrogate in a Java string.
      if (4 * ((bytes.length + 2) / 3) > JVM_LIMIT || !text.equals(new String(bytes, UTF_8)))
        continue;

      if (remaining < 0) {
        // ASM's upper bound accounts for wide constants and branches after code grows.
        var size = new CodeSizeEvaluator(null);
        method.accept(size);
        remaining = JVM_LIMIT - size.getMaxSize();
      }
      if (remaining < EXTRA_CODE) break;
      method.instructions.insertBefore(ldc, decode(Base64.getEncoder().encodeToString(bytes)));
      method.instructions.remove(ldc);
      remaining -= EXTRA_CODE;
      // Count each replaced literal for the {count} placeholder in @TransformerInfo.
      recordTransformation();
      changed = true;
    }

    // The replacement peaks at four slots and leaves one String, just like the old LDC.
    if (changed) method.maxStack += EXTRA_STACK;
    return changed;
  }

  /**
   * Emits {@code new String(Base64.getDecoder().decode(encoded), UTF_8).intern()}.
   * The output runs on the JDK alone because every instruction references a JDK class.
   */
  private static InsnList decode(String encoded) {
    var code = new InsnList();
    // The constructor consumes one reference. DUP keeps the other for intern().
    code.add(new TypeInsnNode(NEW, "java/lang/String"));
    code.add(new InsnNode(DUP));

    // decode(String) consumes the decoder and encoded text, leaving a byte array.
    code.add(
        new MethodInsnNode(
            INVOKESTATIC, "java/util/Base64", "getDecoder", "()Ljava/util/Base64$Decoder;", false));
    code.add(new LdcInsnNode(encoded));
    code.add(
        new MethodInsnNode(
            INVOKEVIRTUAL, "java/util/Base64$Decoder", "decode", "(Ljava/lang/String;)[B", false));

    // Pass UTF_8 explicitly so the result is independent of the machine's default charset.
    code.add(
        new FieldInsnNode(
            GETSTATIC, "java/nio/charset/StandardCharsets", "UTF_8", "Ljava/nio/charset/Charset;"));
    code.add(
        new MethodInsnNode(
            INVOKESPECIAL, "java/lang/String", "<init>", "([BLjava/nio/charset/Charset;)V", false));
    // Java literals are interned. Preserve reference comparisons with other literals.
    code.add(
        new MethodInsnNode(
            INVOKEVIRTUAL, "java/lang/String", "intern", "()Ljava/lang/String;", false));
    return code;
  }
}
