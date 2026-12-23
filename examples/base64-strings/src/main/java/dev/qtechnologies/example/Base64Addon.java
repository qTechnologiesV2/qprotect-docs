package dev.qtechnologies.example;

import dev.mdma.qprotect.api.extension.ExtensionRegistry;
import dev.mdma.qprotect.api.extension.QProtectAddon;
import dev.mdma.qprotect.api.extension.QProtectExtension;

/**
 * qProtect finds this class through {@code META-INF/services/dev.mdma.qprotect.api.extension.QProtectAddon}.
 * If you rename the provider, update the fully qualified class name in that file too.
 *
 * <p>{@link QProtectExtension} identifies the whole add-on and declares the API version it needs.
 * One add-on can register several transformers, each with its own settings.
 */
@QProtectExtension(id = "example.base64", name = "Base64 Strings", apiVersion = "2.0.0")
public final class Base64Addon extends QProtectAddon {
  @Override
  public void register(ExtensionRegistry registry) {
    // The GUI inspects Base64Strings.class to discover its properties. The job runner calls
    // the constructor reference with an ExtensionContext before binding the project's settings.
    registry.transformer(Base64Strings.class, Base64Strings::new);
  }
}
